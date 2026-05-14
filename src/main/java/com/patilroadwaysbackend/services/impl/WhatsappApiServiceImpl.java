package com.patilroadwaysbackend.services.impl;
import com.patilroadwaysbackend.modals.requesetDtos.DriverWhatsappRequestDto;
import com.patilroadwaysbackend.modals.requesetDtos.LrWhatsappRequestDto;
import com.patilroadwaysbackend.services.MediaCacheService;
import com.patilroadwaysbackend.services.WhatsAppLogService;
import com.patilroadwaysbackend.services.WhatsappApiService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;

@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsappApiServiceImpl implements WhatsappApiService {

    private final WebClient webClient;
    private final MediaCacheService cacheService;
    private final WhatsAppLogService logService;

    @Value("${whatsapp.phone.number.id}")
    private String phoneNumberId;

    private final Map<String, Object> locks = new ConcurrentHashMap<>();
    private final Semaphore semaphore = new Semaphore(5);

    // 🔹 Upload Media with Retry + Cache
    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    @Override
    public String uploadMedia(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        synchronized (locks.computeIfAbsent(fileName, k -> new Object())) {
            String cached = cacheService.get(fileName);
            if (cached != null) {
                log.info("Using cached media_id for file: {}", fileName);
                return cached;
            }

            File tempFile = File.createTempFile("upload-", fileName);
            file.transferTo(tempFile);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("messaging_product", "whatsapp");
            body.add("file", new FileSystemResource(tempFile));

            log.info("Uploading media to WhatsApp...");

            Map response = webClient.post()
                    .uri("/" + phoneNumberId + "/media")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .bodyValue(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, res ->
                            res.bodyToMono(String.class).map(error -> {
                                log.error("Media Upload Error: {}", error);
                                return new RuntimeException(error);
                            })
                    )
                    .bodyToMono(Map.class)
                    .block();

            String mediaId = (String) response.get("id");

            // ✅ Store in cache
            cacheService.put(fileName, mediaId);

            log.info("Media uploaded successfully. media_id={}", mediaId);

            return mediaId;
        }
    }

    // 🔹 Send Template Message
    @Retryable(
            value = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000)
    )
    @Override
    public void sendTemplate(DriverWhatsappRequestDto req) {

        Map<String, Object> payload = Map.of(
                "messaging_product", "whatsapp",
                "to", req.getTo(),
                "type", "template",
                "template", Map.of(
//                        "name", "purchase_receipt_3",
                        "name", "memo_template_1",
                        "language", Map.of("code", "mr"),
                        "components", List.of(
                                // BODY
                                Map.of(
                                        "type", "body",
                                        "parameters", List.of(
                                                Map.of("type", "text", "text", sanitize(req.getName())),
                                                Map.of("type", "text", "text", sanitize(req.getLrNumber())),
                                                Map.of("type", "text", "text", sanitize(req.getDate())),
                                                Map.of("type", "text", "text", sanitize(req.getDriverName())),
                                                Map.of("type", "text", "text", sanitize(req.getDriverPhone())),
                                                Map.of("type", "text", "text", sanitize(req.getVehicleNo()))
                                        )
                                )
                        )
                )
        );

        log.info("Sending WhatsApp template to {}", req.getTo());

        try {
            semaphore.acquire();
            webClient.post()
                    .uri("/" + phoneNumberId + "/messages")
                    .bodyValue(payload)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, res ->
                            res.bodyToMono(String.class).map(error -> {
                                log.error("META ERROR: {}", error);
                                logService.logFailure(
                                        req.getTo(),
                                        payload.toString(),
                                        error
                                );

                                return new RuntimeException(error);
                            })
                    )
                    .bodyToMono(String.class)
                    .doOnSuccess(res -> {
                        log.info("Message sent: {}", res);
                        logService.logSuccess(
                                req.getTo(),
                                payload.toString(),
                                res
                        );
                    })
                    .doOnError(err -> {
                        log.error("Error: {}", err.getMessage());
                        logService.logFailure(
                                req.getTo(),
                                payload.toString(),
                                err.getMessage()
                        );
                    })
                    .doFinally(signal -> semaphore.release())
                    .subscribe();
        } catch (Exception e) {
            logService.logFailure(
                    req.getTo(),
                    payload.toString(),
                    e.getMessage()
            );
            throw new RuntimeException(e);
        }
    }

    private String sanitize(String input) {
        if (input == null) return "";

        return input
                .replaceAll("[\\n\\t]", " ")   // remove newline & tab
                .replaceAll(" {2,}", " ")      // remove multiple spaces
                .trim();
    }

    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    @Override
    public void sendLrTemplate(LrWhatsappRequestDto req, String mediaId) {

        Map<String, Object> payload = Map.of(
                "messaging_product", "whatsapp",
                "to", req.getTo(),
                "type", "template",
                "template", Map.of(
                        "name", "customer_order_invoice",
                        "language", Map.of("code", "mr"),
                        "components", List.of(

                                // HEADER
                                Map.of(
                                        "type", "header",
                                        "parameters", List.of(
                                                Map.of(
                                                        "type", "document",
                                                        "document", Map.of(
                                                                "id", mediaId,
                                                                "filename", "receipt.pdf"
                                                        )
                                                )
                                        )
                                ),

                                // BODY
                                Map.of(
                                        "type", "body",
                                        "parameters", List.of(
                                                Map.of("type", "text", "text", sanitize(req.getCustomerName())),
                                                Map.of("type", "text", "text", sanitize(req.getLrNo())),
                                                Map.of("type", "text", "text", sanitize(req.getLrDate())),
                                                Map.of("type", "text", "text", sanitize(req.getPartyName()))
                                        )
                                )
                        )
                )
        );

        log.info("Sending WhatsApp template to {}", req.getTo());

        try {
            semaphore.acquire();
            webClient.post()
                    .uri("/" + phoneNumberId + "/messages")
                    .bodyValue(payload)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, res ->
                            res.bodyToMono(String.class).map(error -> {
                                log.error("META ERROR: {}", error);
                                logService.logFailure(req.getTo(), payload.toString(), error);

                                return new RuntimeException(error);
                            })
                    )
                    .bodyToMono(String.class)
                    .doOnSuccess(res -> {
                        log.info("Message sent: {}", res);
                        logService.logSuccess(req.getTo(), payload.toString(), res);
                    })
                    .doOnError(err -> {
                        log.error("Error: {}", err.getMessage());
                        logService.logFailure(req.getTo(), payload.toString(), err.getMessage());
                    })
                    .doFinally(signal -> semaphore.release())
                    .subscribe();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    @Override
    public void sendOrderReceivedTemplate(LrWhatsappRequestDto req, String mediaId) {
        Map<String, Object> payload = Map.of(
                "messaging_product", "whatsapp",
                "to", req.getTo(),
                "type", "template",
                "template", Map.of(
                        "name", "order_delivered",
                        "language", Map.of("code", "mr"),
                        "components", List.of(

                                // HEADER
                                Map.of(
                                        "type", "header",
                                        "parameters", List.of(
                                                Map.of(
                                                        "type", "image",
                                                        "image", Map.of(
                                                                "id", mediaId
                                                        )
                                                )
                                        )
                                ),

                                // BODY
                                Map.of(
                                        "type", "body",
                                        "parameters", List.of(
                                                Map.of("type", "text", "text", sanitize(req.getCustomerName())),
                                                Map.of("type", "text", "text", sanitize(req.getLrNo())),
                                                Map.of("type", "text", "text", sanitize(req.getMoreInfo())),
                                                Map.of("type", "text", "text", sanitize(req.getLrDate()))
                                        )
                                )
                        )
                )
        );

        log.info("Sending WhatsApp template to {}", req.getTo());

        try {
            semaphore.acquire();
            webClient.post()
                    .uri("/" + phoneNumberId + "/messages")
                    .bodyValue(payload)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, res ->
                            res.bodyToMono(String.class).map(error -> {
                                log.error("META ERROR: {}", error);
                                logService.logFailure(
                                        req.getTo(),
                                        payload.toString(),
                                        error
                                );
                                return new RuntimeException(error);
                            })
                    )
                    .bodyToMono(String.class)
                    .doOnSuccess(res -> {
                        log.info("Message sent: {}", res);
                        logService.logSuccess(
                                req.getTo(),
                                payload.toString(),
                                res
                        );
                    })
                    .doOnError(err -> {
                        log.error("Error: {}", err.getMessage());
                        logService.logFailure(
                                req.getTo(),
                                payload.toString(),
                                err.getMessage()
                        );
                    })
                    .doFinally(signal -> semaphore.release())
                    .subscribe();
        } catch (Exception e) {
            logService.logFailure(
                    req.getTo(),
                    payload.toString(),
                    e.getMessage()
            );
            throw new RuntimeException(e);
        }
    }

    // 🔹 Fallback (Optional)
    @Recover
    public String recoverUpload(Exception ex, MultipartFile file) {
        log.error("Upload failed after retries: {}", ex.getMessage());
        return null; // or throw custom exception
    }

    @Recover
    public void recoverSend(Exception ex, LrWhatsappRequestDto req, String mediaId) {
        log.error("Send failed after retries: {}", ex.getMessage());
    }
}

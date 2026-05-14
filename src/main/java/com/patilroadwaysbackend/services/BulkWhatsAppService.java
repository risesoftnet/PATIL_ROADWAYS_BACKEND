package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.requesetDtos.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
@Service
@RequiredArgsConstructor
@Slf4j
public class BulkWhatsAppService {

    private final WhatsappApiService whatsappService;

    private final ExecutorService executor = Executors.newFixedThreadPool(5);

    private static final int BATCH_SIZE = 20;   // ✅ 20 users per batch
    private static final int BATCH_DELAY = 2000; // ✅ 2 sec delay between batches

    public void sendBulk(BulkWhatsappRequestDto request) {

        List<MemoWhatsappNumberDto> numbers = request.getNumbers();

        int total = numbers.size();
        int batches = (int) Math.ceil((double) total / BATCH_SIZE);

        log.info("Total numbers: {}, Total batches: {}", total, batches);

        for (int i = 0; i < batches; i++) {

            int start = i * BATCH_SIZE;
            int end = Math.min(start + BATCH_SIZE, total);

            List<MemoWhatsappNumberDto> batch = numbers.subList(start, end);

            log.info("Processing batch {} ({} to {})", i + 1, start, end);

            for (MemoWhatsappNumberDto number : batch) {

                executor.submit(() -> {
                    try {
                        DriverWhatsappRequestDto dto = new DriverWhatsappRequestDto();
                        dto.setLrNumber(number.getLrNo());
                        dto.setTo(number.getContact());
                        dto.setName(request.getName());
                        dto.setDate(request.getDate());
                        dto.setDriverName(request.getDriverName());
                        dto.setDriverPhone(request.getDriverPhone());
                        dto.setVehicleNo(request.getVehicleNo());

                        whatsappService.sendTemplate(dto);

                        // small delay per message
                        Thread.sleep(300);

                    } catch (Exception e) {
                        log.error("Failed for {}: {}", number, e.getMessage());
                    }
                });
            }

            // ✅ Wait between batches
            try {
                log.info("Waiting {} ms before next batch...", BATCH_DELAY);
                Thread.sleep(BATCH_DELAY);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void sendLrBulk(MultipartFile file, BulkLrWhatsappRequestDto request) throws IOException {

        String mediaId = whatsappService.uploadMedia(file);

        List<String> numbers = request.getNumbers();

        int total = numbers.size();
        int batches = (int) Math.ceil((double) total / BATCH_SIZE);

        log.info("Total numbers: {}, Total batches: {}", total, batches);

        for (int i = 0; i < batches; i++) {

            int start = i * BATCH_SIZE;
            int end = Math.min(start + BATCH_SIZE, total);

            List<String> batch = numbers.subList(start, end);

            log.info("Processing batch {} ({} to {})", i + 1, start, end);

            for (String number : batch) {

                executor.submit(() -> {
                    try {
                        LrWhatsappRequestDto dto = new LrWhatsappRequestDto();
                        dto.setTo(number);
                        dto.setCustomerName(request.getCustomerName());
                        dto.setLrNo(request.getLrNo());
                        dto.setLrDate(request.getLrDate());
                        dto.setPartyName(request.getPartyName());
                        whatsappService.sendLrTemplate(dto, mediaId);

                        // small delay per message
                        Thread.sleep(300);

                    } catch (Exception e) {
                        log.error("Failed for {}: {}", number, e.getMessage());
                    }
                });
            }

            // ✅ Wait between batches
            try {
                log.info("Waiting {} ms before next batch...", BATCH_DELAY);
                Thread.sleep(BATCH_DELAY);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
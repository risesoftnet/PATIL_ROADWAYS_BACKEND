package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.requesetDtos.DriverWhatsappRequestDto;
import com.patilroadwaysbackend.modals.requesetDtos.LrWhatsappRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
public class WhatsAppQueueService {

    private final ExecutorService executor = Executors.newFixedThreadPool(5);

    @Autowired
    private WhatsappApiService whatsappService;

    public void sendAsync(MultipartFile file, LrWhatsappRequestDto request) {

        executor.submit(() -> {
            try {
                String mediaId = whatsappService.uploadMedia(file);
                whatsappService.sendLrTemplate(request, mediaId);
            } catch (Exception e) {
                log.error("Async LR WhatsApp failed: {}", e.getMessage());
            }
        });
    }

    public void sendDeliveredAsync(MultipartFile file, LrWhatsappRequestDto request) {

        executor.submit(() -> {
            try {
                String mediaId = whatsappService.uploadMedia(file);
                whatsappService.sendOrderReceivedTemplate(request, mediaId);
            } catch (Exception e) {
                log.error("Async Order Delivered WhatsApp failed: {}", e.getMessage());
            }
        });
    }

    public void sendDriverAsync(DriverWhatsappRequestDto request) {

        executor.submit(() -> {
            try {
                whatsappService.sendTemplate(request);
            } catch (Exception e) {
                log.error("Async WhatsApp failed: {}", e.getMessage());
            }
        });
    }
}
package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.WhatsAppMessageLog;
import com.patilroadwaysbackend.repositories.WhatsAppMessageLogRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class WhatsAppLogService {

    private final WhatsAppMessageLogRepository repository;

    public void logSuccess(String phone, String payload, String response) {
        WhatsAppMessageLog log = WhatsAppMessageLog.builder()
                .phoneNumber(phone)
                .messageType("TEMPLATE")
                .payload(payload)
                .status("SUCCESS")
                .response(response)
                .createdAt(LocalDateTime.now())
                .build();

        repository.save(log);
    }

    public void logFailure(String phone, String payload, String error) {
        WhatsAppMessageLog log = WhatsAppMessageLog.builder()
                .phoneNumber(phone)
                .messageType("TEMPLATE")
                .payload(payload)
                .status("FAILED")
                .errorMessage(error)
                .createdAt(LocalDateTime.now())
                .build();

        repository.save(log);
    }
}

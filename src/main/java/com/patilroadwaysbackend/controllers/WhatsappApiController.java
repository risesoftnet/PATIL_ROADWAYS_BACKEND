package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.requesetDtos.BulkLrWhatsappRequestDto;
import com.patilroadwaysbackend.modals.requesetDtos.BulkWhatsappRequestDto;
import com.patilroadwaysbackend.modals.requesetDtos.DriverWhatsappRequestDto;
import com.patilroadwaysbackend.modals.requesetDtos.LrWhatsappRequestDto;
import com.patilroadwaysbackend.services.BulkWhatsAppService;
import com.patilroadwaysbackend.services.WhatsAppQueueService;
import com.patilroadwaysbackend.services.WhatsappApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;


@RestController
@RequestMapping("/api/whatsapp")
@CrossOrigin("*")
public class WhatsappApiController {
    @Autowired
    private WhatsappApiService apiService;
    @Autowired
    private WhatsAppQueueService queueService;
    @Autowired
    private BulkWhatsAppService bulkWhatsAppService;

    @PostMapping("/send-lr")
    public ResponseEntity<?> send(
            @RequestParam("file") MultipartFile file,
            @ModelAttribute LrWhatsappRequestDto request
    ) {
        queueService.sendAsync(file, request);
        return ResponseEntity.ok(true);
    }

    @PostMapping("/send-lr-bulk")
    public ResponseEntity<?> sendBulk(
            @RequestParam("file") MultipartFile file,
            @ModelAttribute BulkLrWhatsappRequestDto request
    ) throws IOException {
        bulkWhatsAppService.sendLrBulk(file, request);
        return ResponseEntity.ok(true);
    }

    @PostMapping("/send-driver-details")
    public ResponseEntity<?> sendDriverDetails(
            @ModelAttribute DriverWhatsappRequestDto request
    ) {
        queueService.sendDriverAsync(request);
        return ResponseEntity.ok(true);
    }

    @PostMapping("/send-bulk")
    public ResponseEntity<?> sendBulk(@RequestBody BulkWhatsappRequestDto request) {
        bulkWhatsAppService.sendBulk(request);
        return ResponseEntity.ok(
                Map.of(
                        "status", "SUCCESS",
                        "total", request.getNumbers().size(),
                        "message", "Bulk messages queued 🚀"
                )
        );
    }

    @PostMapping("/send-delivered-info")
    public ResponseEntity<?> sendDeliveredInfo(
            @RequestParam("file") MultipartFile file,
            @ModelAttribute LrWhatsappRequestDto request
    ) {
        queueService.sendDeliveredAsync(file, request);
        return ResponseEntity.ok(true);
    }

}

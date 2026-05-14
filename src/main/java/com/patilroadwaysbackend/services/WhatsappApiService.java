package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.requesetDtos.DriverWhatsappRequestDto;
import com.patilroadwaysbackend.modals.requesetDtos.LrWhatsappRequestDto;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.io.IOException;

public interface WhatsappApiService {
    void sendTemplate(DriverWhatsappRequestDto req);
    void sendLrTemplate(LrWhatsappRequestDto req, String mediaId);
    void sendOrderReceivedTemplate(LrWhatsappRequestDto req, String mediaId);
    String uploadMedia(MultipartFile multipartFile) throws IOException;
}

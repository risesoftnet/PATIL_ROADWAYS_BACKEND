package com.patilroadwaysbackend.modals.requesetDtos;

import com.patilroadwaysbackend.modals.LrInformation;
import com.patilroadwaysbackend.modals.reponses.LrResponse;
import lombok.Data;

import java.util.UUID;

@Data
public class LrReceivedDto {
    private UUID id;
    private String receivedDate;
    private String signedLrPhoto;
    private String LrLuggagePhoto;
    private LrResponse lrInformation;
    private AppUserDto driver;
}

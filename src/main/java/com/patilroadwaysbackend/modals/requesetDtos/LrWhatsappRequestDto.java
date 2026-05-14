package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

@Data
public class LrWhatsappRequestDto {
    private String to;
    private String customerName;
    private String lrNo;
    private String lrDate;
    private String partyName;
    private String moreInfo;
}

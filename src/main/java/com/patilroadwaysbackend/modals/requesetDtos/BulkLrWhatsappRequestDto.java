package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.List;
@Data
public class BulkLrWhatsappRequestDto {
    private List<String> numbers;
    private String customerName;
    private String lrNo;
    private String lrDate;
    private String partyName;
    private String moreInfo;
}

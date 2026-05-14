package com.patilroadwaysbackend.modals.reponses;

import com.patilroadwaysbackend.modals.requesetDtos.PartyDto;
import lombok.Data;

@Data
public class TbbReport {
    private String lrNumber;
    private String date;
    private PartyDto party;
    private Integer packages;
    private Integer totalQuantity;
    private Double amount;
    private String paymentMode;
}

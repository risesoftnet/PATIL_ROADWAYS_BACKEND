package com.patilroadwaysbackend.modals.reponses;

import com.patilroadwaysbackend.modals.requesetDtos.PartyDto;
import lombok.Data;

@Data
public class BothTbbReport {
    private String lrNumber;
    private String date;
    private PartyDto consignee;
    private PartyDto consignor;
    private Integer packages;
    private Integer totalItemQty;
    private Double crossingAmount;
    private Double freight;
    private String paymentMode;
}

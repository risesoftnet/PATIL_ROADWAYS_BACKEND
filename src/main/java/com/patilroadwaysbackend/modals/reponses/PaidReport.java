package com.patilroadwaysbackend.modals.reponses;

import com.patilroadwaysbackend.modals.requesetDtos.PartyDto;
import lombok.Data;

@Data
public class PaidReport {
    private String lrNumber;
    private String date;
    private PartyDto consignee;
    private PartyDto consignor;
    private Integer quantity;
    private Double freight;
    private Double crossFreight;
}

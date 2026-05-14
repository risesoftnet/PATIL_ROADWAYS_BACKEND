package com.patilroadwaysbackend.modals.reponses;

import lombok.Data;

@Data
public class StationWiseBookingResponse {
    private String consigneeAddress;
    private Integer totalLrs;
    private Integer totalPackageQty;
    private Double totalFreight;
}

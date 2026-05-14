package com.patilroadwaysbackend.modals.reponses;

import lombok.Data;

import java.util.UUID;

@Data
public class MemoReportResponse {
    private UUID memoId;
    private String memoNumber;
    private String memoDate;
    private String truckNumber;
    private int lrCount;
    private int quantity;
    private Double freight;
    private Double commission;
    private Double crossFreight;
    private Double TBB;
    private Double paid;
    private Double extraFreight;
    private Double total;
    private Double driverPending;
    private Double driverPaid;
    private Double driverRemaining;
    
}

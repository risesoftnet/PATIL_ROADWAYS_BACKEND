package com.patilroadwaysbackend.modals.reponses;

import lombok.Data;

@Data
public class MemoStatementReport {
    private String memoNumber;
    private String date;
    private String truckNumber;
    private Integer totalLrs;
    private Integer totalQuantity;
    private Double freight;
    private Double commissionAmount;
    private Double crossFreight;
    private Double tbbAmount;
    private Double paidAmount;
    private Double hamaliCharges;
    private Double grossAmount;
    private Double carryForwardBalance;
    private Double paidByDriver;
    private Double netAmount;
}

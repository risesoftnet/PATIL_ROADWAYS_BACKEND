package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class MemoRequestDto {
    private UUID id;
    private String date;
    private Double totalMemoFreight;
    private Float commissionPercentage;
    private Double commissionAmount;
    private Double driverCommissionDiff;
    private Double crossAmount;
    private Double biltyCharges;
    private Double otherCharges;
    private Double paidLrAmount;
    private Double TbbAmount;
    private Double loadingCharges;
    private Double grossAmount;
    private UUID driverId;
    private UUID truckId;
    private List<UUID> lrInformationIds;
    private DriverCreditDto driverCreditDto;
    private Double driverPaidAmount ;
    private Double carryForwardAmount;
    private Double netBalance;
}

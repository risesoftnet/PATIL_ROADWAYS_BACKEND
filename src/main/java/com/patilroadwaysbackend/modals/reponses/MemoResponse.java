package com.patilroadwaysbackend.modals.reponses;

import com.patilroadwaysbackend.modals.requesetDtos.AppUserDto;
import com.patilroadwaysbackend.modals.requesetDtos.TruckDto;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class MemoResponse {
    private UUID id;
    private String date;
    private String memoNo;
    private Double totalMemoFreight;
    private Float commissionPercentage;
    private Double commissionAmount;
    private Double crossAmount;
    private Double biltyCharges;
    private Double otherCharges;
    private Double paidLrAmount;
    private Double TbbAmount;
    private Double loadingCharges;
    private Double grossAmount;
    private Double driverPaidAmount;
    private Double carryForwardAmount;
    private Double driverCommissionDiff;
    private Double netBalance;
    private Boolean isMemoLock;
    private AppUserDto driver;
    private TruckDto truck;
    private List<LrResponse> lr;
}

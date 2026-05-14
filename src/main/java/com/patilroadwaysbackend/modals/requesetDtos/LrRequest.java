package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class LrRequest {
    private UUID id;
    private String lrNumber;
    private String date;
    private String time;
    private Double ItemsTotalAmount;
    private Double labourCharges;
    private Double crossFreight;
    private String paymentMode;
    private Double grandTotal;
    private UUID consigneeId;
    private UUID consignorId;
    private UUID vehicleId;
    private UUID driverId;
    private List<LrItemDto> items;
}

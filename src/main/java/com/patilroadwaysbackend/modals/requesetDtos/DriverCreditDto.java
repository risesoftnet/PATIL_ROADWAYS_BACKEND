package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.UUID;

@Data
public class DriverCreditDto {
    private UUID id;
    private Double carryForwardAmount;
    private Double commisionDifference;
    private Double netBalance;
    private UUID driverId;
}

package com.patilroadwaysbackend.modals.reponses;

import lombok.Data;

import java.util.UUID;

@Data
public class DriverCreditAccountResponse {
    private UUID id;
    private Double carryForwardAmount;
    private Double commisionDifference;
    private Double netBalance;
}

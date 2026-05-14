package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.UUID;

@Data
public class TruckDto {
    private UUID id;
    private String name;
    private String truckNumber;
    private String ownerName;
    private String ownerContact;
    private Integer capacity;
    private Boolean isAvailable;
}

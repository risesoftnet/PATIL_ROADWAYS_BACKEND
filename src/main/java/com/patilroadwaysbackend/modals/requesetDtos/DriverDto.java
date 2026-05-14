package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.UUID;

@Data
public class DriverDto {
    private UUID id;
    private String name;
    private String licenseNumber;
    private String contact;
    private String address;
    private String profileImage;
}

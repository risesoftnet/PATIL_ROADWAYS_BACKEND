package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

@Data
public class DriverWhatsappRequestDto {
    private String to;
    private String lrNumber;        // {{1}}
    private String name;        // {{1}}
    private String date;        // {{2}}
    private String driverName;  // {{3}}
    private String driverPhone; // {{4}}
    private String vehicleNo;   // {{5}}
}

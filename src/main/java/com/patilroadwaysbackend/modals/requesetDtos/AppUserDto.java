package com.patilroadwaysbackend.modals.requesetDtos;

import com.patilroadwaysbackend.modals.Role;
import com.patilroadwaysbackend.modals.reponses.DriverCreditAccountResponse;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AppUserDto {
    private UUID id;
    private String fullName;
    private String username;
    private String contact;
    private String address;
    private String password;
    private String licenseNumber;
    private String imageUrl;
    private String secretKey;
    private String salary;
    private Boolean isLoggedIn;
    private Boolean isMultiFactor;
    private String qrImageCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Role role;
    private DriverCreditAccountResponse driverCreditAccountResponse;
    private String whatsappApiKey;
    private String whatsappSessionId;
    private String whatsappQr;

}

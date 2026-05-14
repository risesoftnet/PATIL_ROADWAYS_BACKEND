package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

@Data
public class VerifyOTP {
    private String username;
    private int otp;
}

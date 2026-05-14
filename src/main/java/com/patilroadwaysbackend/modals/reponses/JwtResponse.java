package com.patilroadwaysbackend.modals.reponses;

import com.patilroadwaysbackend.modals.requesetDtos.RoleDto;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class JwtResponse {
    private UUID userId;
    private String username;
    private String fullName;
    private String jwtToken;
    private RoleDto role;
    private String imageUrl;
    private Boolean isLoggedIn;
    private Boolean isMultiFactor;
    private LocalDateTime updatedAt;
    private String whatsappApiKey;
    private String whatsappSessionId;
    private String whatsappQr;

}

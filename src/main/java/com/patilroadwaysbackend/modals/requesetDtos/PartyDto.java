package com.patilroadwaysbackend.modals.requesetDtos;

import jakarta.persistence.Column;
import lombok.Data;

import java.util.UUID;

@Data
public class PartyDto {
    private UUID id;
    private String name;
    private String contact;
    private String address;
    private String partType;
    private String partyCode;
}

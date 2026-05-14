package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.UUID;

@Data
public class ItemDto {
    private UUID id;
    private String itemName;
    private String itemPrice;
}

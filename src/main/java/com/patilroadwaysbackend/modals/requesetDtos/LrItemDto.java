package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.UUID;

@Data
public class LrItemDto {
    private UUID itemId;
    private String item;
    private String rate;
    private UUID lrItemId;
    private Integer quantity;
    private String weight;
    private Double freightRate;
}

package com.patilroadwaysbackend.modals.reponses;

import com.patilroadwaysbackend.modals.requesetDtos.ItemDto;
import lombok.Data;

import java.util.UUID;

@Data
public class LrItemResponse {
    private UUID lrItemId;
    private Integer quantity;
    private String weight;
    private Double freightRate;
    private String item;
    private UUID itemId;
}

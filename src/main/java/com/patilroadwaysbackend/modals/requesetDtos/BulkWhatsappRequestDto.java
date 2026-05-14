package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.List;

@Data
public class BulkWhatsappRequestDto {
    private List<MemoWhatsappNumberDto> numbers;
    private String name;
    private String date;
    private String driverName;
    private String driverPhone;
    private String vehicleNo;
}

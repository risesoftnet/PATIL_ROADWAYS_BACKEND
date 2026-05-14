package com.patilroadwaysbackend.modals.reponses;

import com.patilroadwaysbackend.modals.AppUser;
import com.patilroadwaysbackend.modals.requesetDtos.*;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class LrResponse {
    private UUID id;
    private String lrNumber;
    private String date;
    private String time;
    private Double ItemsTotalAmount;
    private Double labourCharges;
    private Double crossFreight;
    private String paymentMode;
    private Double grandTotal;
    private PartyDto consignee;
    private PartyDto consignor;
    private List<LrItemResponse> items;
    private Boolean isLrAddedToMemo;
    private Boolean isLrDelivered;
    private TruckDto truckDto;
    private AppUserDto driverId;
}

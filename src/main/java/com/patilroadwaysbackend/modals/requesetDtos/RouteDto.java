package com.patilroadwaysbackend.modals.requesetDtos;

import lombok.Data;

import java.util.UUID;

@Data
public class RouteDto {
    private UUID id;
    private String routeName;
    private String from;
    private String to;
}

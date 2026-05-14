package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.Route;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.RouteDto;

import java.util.List;
import java.util.UUID;

public interface RouteService {

    Route createRoute(RouteDto routeDto);

    RouteDto getRouteById(UUID routeId);

    Route updateRoute(RouteDto routeDto);

    Boolean deleteRoute(UUID routeId);

    PaginatedResponse<RouteDto> getAllRoutes(int pageNo, int size);

    List<RouteDto> search(String keyword);

}

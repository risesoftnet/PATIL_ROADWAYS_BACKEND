package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.Truck;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.TruckDto;

import java.util.List;
import java.util.UUID;

public interface TruckService {

    Truck createTruck(TruckDto truckDto);

    TruckDto getTruckById(UUID truckId);

    Truck updateTruck(UUID truckId, TruckDto truckDto);

    boolean deleteTruck(UUID truckId);

    boolean isTruckAvailable(UUID truckId);

    PaginatedResponse<TruckDto> getAllTrucks(int pageNo , int size);

    List<TruckDto> search(String keyword);
}

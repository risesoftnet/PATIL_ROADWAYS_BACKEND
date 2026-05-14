package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.Driver;
import com.patilroadwaysbackend.modals.requesetDtos.DriverDto;

import java.util.List;
import java.util.UUID;

public interface DriverService {

    Driver createDriver(DriverDto driver);

    DriverDto getDriverById(UUID driverId);

    Driver updateDriver(UUID driverId, DriverDto driver);

    boolean deleteDriver(UUID driverId);

    List<DriverDto> getAllDrivers();

}

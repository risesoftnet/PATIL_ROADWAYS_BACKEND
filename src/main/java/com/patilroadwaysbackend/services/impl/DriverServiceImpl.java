package com.patilroadwaysbackend.services.impl;

import com.patilroadwaysbackend.modals.Driver;
import com.patilroadwaysbackend.modals.requesetDtos.DriverDto;
import com.patilroadwaysbackend.repositories.DriverRepository;
import com.patilroadwaysbackend.services.DriverService;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;

    @Override
    public Driver createDriver(DriverDto driver) {
        Driver driver1 = new Driver();
        driver1.setName(driver.getName());
        driver1.setLicenseNumber(driver.getLicenseNumber());
        driver1.setContact(driver.getContact());
        driver1.setAddress(driver.getAddress());
        return driverRepository.save(driver1);
    }

    @Override
    public DriverDto getDriverById(UUID driverId) {
        return driverResponse(driverRepository.findById(driverId).orElseThrow(() -> new RuntimeException("Driver not found")));
    }

    /**
     * Convert Driver entity to DriverDto
     * @param driver
     * @return
     */
    public DriverDto driverResponse(Driver driver){
        DriverDto driverDto = new DriverDto();
        driverDto.setId(driver.getId());
        driverDto.setName(driver.getName());
        driverDto.setLicenseNumber(driver.getLicenseNumber());
        driverDto.setContact(driver.getContact());
        driverDto.setAddress(driver.getAddress());
        driverDto.setProfileImage(driver.getProfileImage());
        return driverDto;
    }

    @Override
    public Driver updateDriver(UUID driverId, DriverDto driver) {
        Optional<Driver> optionalDriver = driverRepository.findById(driverId);
        if (optionalDriver.isPresent()){
            Driver existingDriver = optionalDriver.get();
            existingDriver.setName(driver.getName());
            existingDriver.setLicenseNumber(driver.getLicenseNumber());
            existingDriver.setContact(driver.getContact());
            existingDriver.setAddress(driver.getAddress());
            return driverRepository.save(existingDriver);
        }else {
            throw new RuntimeException("Driver not found");
        }
    }

    @Override
    public boolean deleteDriver(UUID driverId) {
        Optional<Driver> driverOptional = driverRepository.findById(driverId);
        if (driverOptional.isPresent()){
            driverRepository.delete(driverOptional.get());
            return true;
        }
        return false;
    }

    @Override
    public List<DriverDto> getAllDrivers() {
        List<Driver> driverList = driverRepository.findAll();
        if (!driverList.isEmpty()){
            return driverList.stream().map(this::driverResponse).toList();
        }
        return null;
    }


}

package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.Driver;
import com.patilroadwaysbackend.modals.requesetDtos.DriverDto;
import com.patilroadwaysbackend.services.AppUserService;
import com.patilroadwaysbackend.services.DriverService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/driver")
@AllArgsConstructor
@CrossOrigin("*")
public class DriverController {

    private final DriverService driverService;

    private final AppUserService appUserService;


//    @PostMapping("/login-driver")
//    public ResponseEntity<?> loginDriver(@RequestParam String contact) {
//        Driver driver = driverService.loginDriver(contact);
//        return ResponseEntity.ok(driver);
//    }


    @PostMapping("/create")
    public ResponseEntity<?> createDriver(@RequestBody DriverDto driverDto) {
        return ResponseEntity.ok(driverService.createDriver(driverDto));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllDrivers(@RequestParam(defaultValue = "0") int pageNo,
                                           @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(appUserService.getAllDrivers(pageNo, size));
    }

    @GetMapping("/get-by-id")
    public ResponseEntity<?> getDriverById(@RequestParam UUID id) {
        return ResponseEntity.ok(driverService.getDriverById(id));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateDriver(@RequestParam UUID id, @RequestBody DriverDto driverDto) {
        return ResponseEntity.ok(driverService.updateDriver(id, driverDto));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteDriver(@RequestParam UUID id) {
        return ResponseEntity.ok(driverService.deleteDriver(id));
    }
}

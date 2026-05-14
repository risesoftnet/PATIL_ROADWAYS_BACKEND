package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.requesetDtos.TruckDto;
import com.patilroadwaysbackend.services.TruckService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/truck")
@AllArgsConstructor
@CrossOrigin("*")
public class TruckController {

    private final TruckService truckService;

    @PostMapping("/create")
    public ResponseEntity<?> createTruck(@RequestBody TruckDto truckDto){
        return ResponseEntity.ok(truckService.createTruck(truckDto));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllTrucks(@RequestParam(defaultValue = "0") int pageNo,
                                          @RequestParam(defaultValue = "10") int size){
        return ResponseEntity.ok(truckService.getAllTrucks(pageNo, size));
    }

    @GetMapping("/get-by-id")
    public ResponseEntity<?> getTruckById(@RequestParam UUID id){
        return ResponseEntity.ok(truckService.getTruckById(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateTruck(@PathVariable UUID id, @RequestBody TruckDto truckDto){
        return ResponseEntity.ok(truckService.updateTruck(id, truckDto));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteTruck(@PathVariable UUID id){
        return ResponseEntity.ok(truckService.deleteTruck(id));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchTrucks(@RequestParam String keyword){
        return ResponseEntity.ok(truckService.search(keyword));
    }
}

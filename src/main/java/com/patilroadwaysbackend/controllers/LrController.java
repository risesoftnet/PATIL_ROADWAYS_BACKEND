package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.requesetDtos.LrRequest;
import com.patilroadwaysbackend.services.LrService;
import com.patilroadwaysbackend.services.impl.LrServiceImpl;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/lr")
@AllArgsConstructor
@CrossOrigin("*")
public class LrController {

    private final LrService lrService;

    @PostMapping("/create")
    public ResponseEntity<?> createLr(@RequestBody LrRequest lrRequest){
        return ResponseEntity.ok(lrService.createLr(lrRequest));
    }

    @GetMapping("/latest-lr-number")
    public ResponseEntity<?> getLatestLrNumber(){
        return ResponseEntity.ok(lrService.latestLrNumber());
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateLr(@RequestBody LrRequest lrRequest){
        return ResponseEntity.ok(lrService.updateLr(lrRequest));
    }

    @GetMapping("/get-by-id")
    public ResponseEntity<?> getLrById(@RequestParam UUID id){
        return ResponseEntity.ok(lrService.getLrById(id));
    }

    @GetMapping("/get-today-lrs-by-truck-id")
    public ResponseEntity<?> getTodayLrByTruckId(@RequestParam UUID id){
        return ResponseEntity.ok(lrService.getAllTodayLrByTruckId(id));
    }

    @GetMapping("/get-by-lr-number")
    public ResponseEntity<?> getLrByLrNumber(@RequestParam String lrNumber){
        return ResponseEntity.ok(lrService.getLrByLrNumber(lrNumber));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteLrById(@RequestParam UUID id){
        return ResponseEntity.ok(lrService.deleteLr(id));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllLrs(@RequestParam(defaultValue = "0") int pageNo,
                                       @RequestParam(defaultValue = "10") int size){
        return ResponseEntity.ok(lrService.getAllLrs(size,pageNo));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchLrs(@RequestParam String keyword){
        return ResponseEntity.ok(lrService.search(keyword));
    }



}

package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.requesetDtos.MemoRequestDto;
import com.patilroadwaysbackend.services.MemoService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/memo")
@AllArgsConstructor
@CrossOrigin("*")
public class MemoController {

    private final MemoService memoService;

    @PostMapping("/create")
    public ResponseEntity<?> createMemo(@RequestBody MemoRequestDto memoRequestDto) throws Exception {
        return ResponseEntity.ok(memoService.createMemo(memoRequestDto));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateMemo(@RequestBody MemoRequestDto memoRequestDto){
        return ResponseEntity.ok(memoService.updateMemo(memoRequestDto));
    }

    @GetMapping("/get-by-id")
    public ResponseEntity<?> getMemo(@RequestParam UUID id){
        return ResponseEntity.ok(memoService.getMemoById(id));
    }

    @GetMapping("/get-by-memo-no")
    public ResponseEntity<?> getMemoByMemoNo(@RequestParam String memoNo){
        return ResponseEntity.ok(memoService.getMemoByMemoNo(memoNo));
    }

    @GetMapping("/get-all")
    public ResponseEntity<?> getAllMemo(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size){
        return ResponseEntity.ok(memoService.getAllMemos(page, size));
    }

    @GetMapping("/get-all-memo-by-driver")
    public ResponseEntity<?> getAllMemoByDriver(@RequestParam UUID id,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size){
        return ResponseEntity.ok(memoService.getAllMemosByDriver(id, page, size));
    }

    @GetMapping("/get-memo-by-driver-and-date")
    public ResponseEntity<?> getMemoByDriverIdAndDate(@RequestParam UUID id, @RequestParam String date){
        return ResponseEntity.ok(memoService.getMemoByDriverIdAndDate(id, date));
    }

    @GetMapping("/get-memo-by-truck-and-date")
    public ResponseEntity<?> getMemoByTruckIdAndDate(@RequestParam UUID id, @RequestParam String date){
        return ResponseEntity.ok(memoService.getMemoByVehicleIdAndDate(id, date));
    }

    @GetMapping("/get-driver-latest-lr-list")
    public ResponseEntity<?> getLatestDriverLrList(@RequestParam UUID id){
        return ResponseEntity.ok(memoService.getAllLrOfMemoByDriver(id));
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String keyword ){
        return ResponseEntity.ok(memoService.search(keyword));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteMemo(@RequestParam UUID id) {
        return ResponseEntity.ok(memoService.deleteMemoById(id));
    }

    @GetMapping("/get-by-driver")
    public ResponseEntity<?> getMemoByDriver(@RequestParam UUID driverId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(memoService.getMemoByDriver(driverId, page, size));
    }

    @GetMapping("/get-by-dates")
    public ResponseEntity<?> getMemosByDates(@RequestParam String fromDate,
                                                @RequestParam String toDate) {
        return ResponseEntity.ok(memoService.getMemosByDates(fromDate, toDate));
    }

    @GetMapping("/get-latest-memo-number")
    public ResponseEntity<?> getLatestMemoNumber() {
        return ResponseEntity.ok(memoService.getLatestMemoNumber());
    }

    @GetMapping("/get-memo-by-lr-number")
    public ResponseEntity<?> getLatestMemoNumber(@RequestParam String lrNumber) {
        return ResponseEntity.ok(memoService.getMemoByLrNumber(lrNumber));
    }

    @GetMapping("/report")
    public ResponseEntity<?> getMemoReport(@RequestParam String fromDate,
                                           @RequestParam String toDate) {
        return ResponseEntity.ok(memoService.generateMemoReport(fromDate, toDate));
    }


    @GetMapping("/re-correct-memo")
    public ResponseEntity<?> reCorrectMemo() {
        return ResponseEntity.ok(memoService.updateMemoByDriver());
    }


}

package com.patilroadwaysbackend.controllers;


import com.patilroadwaysbackend.services.LrService;
import com.patilroadwaysbackend.services.MemoService;
import com.patilroadwaysbackend.services.PartyService;
import com.patilroadwaysbackend.services.impl.PartyServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/report")
@AllArgsConstructor
@CrossOrigin("*")
public class ReportController {

    private final LrService lrService;
    private final MemoService memoService;
    private final PartyService partyService;

    @GetMapping("/get-stationwise-booking-report")
    public ResponseEntity<?> getStationWiseBookingReport(){
        return ResponseEntity.ok(lrService.getStationWiseBookingReport());
    }

    @GetMapping("/get-crossing-report-by-dates")
    public ResponseEntity<?> getStationWiseBookingReport(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate){
        return ResponseEntity.ok(lrService.getCrossingReportByStartAndEndDate(startDate, endDate));
    }

    @GetMapping("/get-paid-report-by-dates")
    public ResponseEntity<?> getPaidReport(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate){
        return ResponseEntity.ok(lrService.getPaidReportByStartAndEndDate(startDate, endDate));
    }

    @GetMapping("/get-tbb-report-by-dates-and-party")
    public ResponseEntity<?> getTbbReport(
            @RequestParam("partyId") UUID partyId,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate){
        return ResponseEntity.ok(lrService.getTbbReportByPartyAndStartAndEndDate(partyId, startDate, endDate));
    }

    @GetMapping("/get-both-tbb-report-by-dates")
    public ResponseEntity<?> getBothTbbReport(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate){
        return ResponseEntity.ok(lrService.getBothTbbReportByStartAndEndDate(startDate, endDate));
    }

    @GetMapping("/get-booking-report-by-dates")
    public ResponseEntity<?> getBookingReport(
            @RequestParam("paymentMode") String paymentMode,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate){
        return ResponseEntity.ok(lrService.getBookingReportByStartAndEndDate(paymentMode, startDate, endDate));
    }

    @GetMapping("/get-booking-report-by-dates-and-consignee")
    public ResponseEntity<?> getBookingReportByConsignee(
            @RequestParam("consigneeId") UUID consigneeId,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam("paymentMode") String paymentMode){
        return ResponseEntity.ok(lrService.getBookingReportByConsigneeStartAndEndDate(consigneeId, startDate, endDate, paymentMode));
    }

    @GetMapping("/get-booking-report-by-dates-and-consignor")
    public ResponseEntity<?> getBookingReportByConsignor(
            @RequestParam("consignorId") UUID consignorId,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam("paymentMode") String paymentMode){
        return ResponseEntity.ok(lrService.getBookingReportByConsignorStartAndEndDate(consignorId, startDate, endDate, paymentMode));
    }

    @GetMapping("/get-memo-statement-report-by-dates-and-vehicle")
    public ResponseEntity<?> getMemoStatementReport(
            @RequestParam("vehicle") String vehicle,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate){
        return ResponseEntity.ok(memoService.getMemoStatementReportByStartAndEndDateAndVehicle(startDate, endDate, vehicle));
    }

    @GetMapping("/get-stock-report-by-dates")
    public ResponseEntity<?> getStockReport(
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate){
        return ResponseEntity.ok(lrService.getStockReportByDates(startDate, endDate));
    }

    @GetMapping("/get-inactive-party-report")
    public ResponseEntity<?> getInactivePartyDetails(){
        return ResponseEntity.ok(partyService.getInactivePartiesForLastMonth());
    }

    @GetMapping("/get-today-all-memo-lrs-by-app-user")
    public ResponseEntity<?> getTodayAllMemoByDriver(@RequestParam UUID id){
        return ResponseEntity.ok(memoService.getAllMemosLrsByAppUserId(id));
    }

    @GetMapping("/get-today-all-completed-memo-lrs-by-app-user")
    public ResponseEntity<?> getCompletedAllMemoByDriver(@RequestParam UUID id){
        return ResponseEntity.ok(memoService.getAllMemosLrsByAppUserIdAndLrDeliveryStatus(id, true));
    }

    @GetMapping("/get-today-all-pending-memo-lrs-by-app-user")
    public ResponseEntity<?> getPendingAllMemoByDriver(@RequestParam UUID id){
        return ResponseEntity.ok(memoService.getAllMemosLrsByAppUserIdAndLrDeliveryStatus(id, false));
    }
}

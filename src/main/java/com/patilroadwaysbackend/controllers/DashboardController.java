package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.WhatsAppMessageLog;
import com.patilroadwaysbackend.repositories.WhatsAppMessageLogRepository;
import com.patilroadwaysbackend.services.DashboardService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@AllArgsConstructor
@CrossOrigin("*")
public class DashboardController {

    private final DashboardService dashboardService;

    private final WhatsAppMessageLogRepository repository;

    @GetMapping("/get-total-party")
    public ResponseEntity<?> getTotalParties(){
        return ResponseEntity.ok(dashboardService.totalParty());
    }
    @GetMapping("/get-total-vehicles")
    public ResponseEntity<?> getTotalVehicles(){
        return ResponseEntity.ok(dashboardService.totalVehicles());
    }
    @GetMapping("/get-total-drivers")
    public ResponseEntity<?> getTotalDrivers(){
        return ResponseEntity.ok(dashboardService.totalDrivers());
    }
    @GetMapping("/get-total-items")
    public ResponseEntity<?> getTotalItems(){
        return ResponseEntity.ok(dashboardService.totalItems());
    }
    @GetMapping("/get-total-routes")
    public ResponseEntity<?> getTotalRoutes(){
        return ResponseEntity.ok(dashboardService.totalRoutes());
    }
    @GetMapping("/get-total-lrs")
    public ResponseEntity<?> getTotalLrs(){
        return ResponseEntity.ok(dashboardService.totalLrs());
    }
    @GetMapping("/get-total-delivered-lrs")
    public ResponseEntity<?> getTotalDeliveredLrs(){
        return ResponseEntity.ok(dashboardService.totalDeliveredLrs());
    }
    @GetMapping("/get-total-pending-lrs")
    public ResponseEntity<?> getTotalPendingLrs(){
        return ResponseEntity.ok(dashboardService.totalPendingLrs());
    }
    @GetMapping("/get-total-stock-lr")
    public ResponseEntity<?> getTotalStockLrs(){
        return ResponseEntity.ok(dashboardService.totalStockLr());
    }
    @GetMapping("/get-total-lr-month-wise-delivered-report")
    public ResponseEntity<?> getTotalDeliveredReport(){return ResponseEntity.ok(dashboardService.getMonthlyDeliveredCount());}

    @GetMapping("/total-message-sent")
    public long totalSent() {
        return repository.countByStatus("SUCCESS");
    }
    @GetMapping("/total-message-failed")
    public long totalFailed() {
        return repository.countByStatus("FAILED");
    }

    @GetMapping("/total-today-message-sent")
    public long totalTodayMessages() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        return repository.findByCreatedAtBetweenAndStatus(startOfDay, endOfDay, "SUCCESS").size();
    }

    @GetMapping("/total-today-message-failed")
    public long totalTodayFailedMessages() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        return repository.findByCreatedAtBetweenAndStatus(startOfDay, endOfDay, "FAILED").size();
    }

    @GetMapping("/total-sent-messages-by-month-year")
    public long getSentLogsByMonthAndStatus(int year, int month) {
        LocalDateTime startDate = LocalDate.of(year, month, 1).atStartOfDay();
        LocalDateTime endDate = startDate.plusMonths(1).minusNanos(1);
        return repository
                .findByCreatedAtBetweenAndStatus(startDate, endDate, "SUCCESS").size();
    }

    @GetMapping("/total-failed-messages-by-month-year")
    public long getFailedLogsByMonthAndStatus(int year, int month) {
        LocalDateTime startDate = LocalDate.of(year, month, 1).atStartOfDay();
        LocalDateTime endDate = startDate.plusMonths(1).minusNanos(1);
        return repository
                .findByCreatedAtBetweenAndStatus(startDate, endDate, "FAILED").size();
    }

}

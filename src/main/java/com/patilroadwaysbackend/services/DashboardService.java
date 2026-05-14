package com.patilroadwaysbackend.services;

import java.util.List;
import java.util.Map;

public interface DashboardService {
    int totalParty();
    int totalVehicles();
    int totalDrivers();
    int totalItems();
    int totalRoutes();
    int totalLrs();
    int totalDeliveredLrs();
    int totalPendingLrs();
    int totalStockLr();
    List<Map<String, Object>> getMonthlyDeliveredCount();
}

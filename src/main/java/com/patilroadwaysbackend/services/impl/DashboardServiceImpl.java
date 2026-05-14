package com.patilroadwaysbackend.services.impl;

import com.patilroadwaysbackend.modals.LrInformation;
import com.patilroadwaysbackend.modals.Party;
import com.patilroadwaysbackend.repositories.*;
import com.patilroadwaysbackend.services.DashboardService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final PartyRepository partyRepository;
    private final TruckRepository truckRepository;
    private final AppUserRepository appUserRepository;
    private final ItemRepository itemRepository;
    private final RouteRepository routeRepository;
    private final LrInformationRepository lrInformationRepository;

    @Override
    public int totalParty() {
        return partyRepository.findAll().size();
    }

    @Override
    public int totalVehicles() {
        return truckRepository.findAll().size();
    }

    @Override
    public int totalDrivers() {
        return appUserRepository.findAll().size();
    }

    @Override
    public int totalItems() {
        return itemRepository.findAll().size();
    }

    @Override
    public int totalRoutes() {
        return routeRepository.findAll().size();
    }

    @Override
    public int totalLrs() {
        return lrInformationRepository.findAll().size();
    }

    @Override
    public int totalDeliveredLrs() {
        return lrInformationRepository.findAll().stream().filter(lr -> Boolean.TRUE.equals(lr.getIsLrDelivered())).toList().size();
    }

    @Override
    public int totalPendingLrs() {
        return lrInformationRepository.findAll().stream().filter(lr -> Boolean.FALSE.equals(lr.getIsLrDelivered())).toList().size();
    }

    @Override
    public int totalStockLr() {
        return lrInformationRepository.findAll().stream().filter(lr -> Boolean.FALSE.equals(lr.getIsLrAddedToMemo())).toList().size();
    }

    @Override
    public List<Map<String, Object>> getMonthlyDeliveredCount() {

        return lrInformationRepository.findAll().stream()
                .filter(lr -> Boolean.TRUE.equals(lr.getIsLrDelivered()))
                .collect(Collectors.groupingBy(
                        lr -> LocalDate.parse(lr.getDate()).getMonth(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .map(e -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("monthEnum", e.getKey()); // Keep Month enum for sorting
                    map.put("month", e.getKey().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)); // Jan, Feb
                    map.put("deliveredLr", e.getValue());
                    return map;
                })
                .sorted(Comparator.comparing(m -> (Month) m.get("monthEnum")))
                .peek(m -> {          // remove temp field before returning
                    m.remove("monthEnum");
                })
                .toList();
    }



}

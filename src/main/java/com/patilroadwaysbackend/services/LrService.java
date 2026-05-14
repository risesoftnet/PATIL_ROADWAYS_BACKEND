package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.reponses.*;
import com.patilroadwaysbackend.modals.requesetDtos.LrRequest;

import java.util.List;
import java.util.UUID;

public interface LrService {

    LrResponse createLr(LrRequest lrRequest);

    String latestLrNumber();

    LrResponse getLrById(UUID id);

    LrResponse updateLr(LrRequest lrRequest);

    boolean deleteLr(UUID id);

    PaginatedResponse<LrResponse> getAllLrs(int size, int pageNo);

    List<LrResponse> searchLrForMemo(String keyword);
    List<LrResponse> getAllTodayLrByTruckId(UUID truckId);
    List<LrResponse> search(String keyword);

    LrResponse getLrByLrNumber(String lrNumber);

    List<StationWiseBookingResponse> getStationWiseBookingReport();

    List<CrossingReport> getCrossingReportByStartAndEndDate(String startDate, String endDate);
    List<PaidReport> getPaidReportByStartAndEndDate(String startDate, String endDate);
    List<TbbReport> getTbbReportByPartyAndStartAndEndDate(UUID partyId, String startDate, String endDate);
    List<BothTbbReport> getBothTbbReportByStartAndEndDate(String startDate, String endDate);

    List<BothTbbReport> getBookingReportByStartAndEndDate(String paymentMode, String startDate, String endDate);
    List<BothTbbReport> getBookingReportByConsigneeStartAndEndDate(UUID consigneeId, String startDate, String endDate, String paymentMode);
    List<BothTbbReport> getBookingReportByConsignorStartAndEndDate(UUID consignorId, String startDate, String endDate, String paymentMode);

    List<LrResponse> getStockReportByDates(String startDate, String endDate);

}

package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.reponses.*;
import com.patilroadwaysbackend.modals.requesetDtos.MemoRequestDto;

import java.util.List;
import java.util.UUID;

public interface MemoService {

    MemoResponse createMemo(MemoRequestDto memoRequestDto) throws Exception;

    Boolean updateMemo(MemoRequestDto memoRequestDto);

    MemoResponse getMemoById(UUID id);
    MemoResponse getMemoByMemoNo(String memoNo);
    MemoResponse getMemoByLrNumber(String lrNumber);
    MemoResponse getMemoByDriverIdAndDate(UUID id, String date);
    MemoResponse getMemoByVehicleIdAndDate(UUID id, String date);

    Boolean deleteMemoById(UUID id);

    PaginatedResponse<MemoResponse> getAllMemos(int page, int size);

    List<MemoResponse> search(String keyword);

    PaginatedResponse<MemoResponse> getMemoByDriver(UUID driverId, int page, int size);

    List<MemoResponse> getMemosByDates(String fromDate, String toDate);

    String getLatestMemoNumber();

    List<MemoReportResponse> generateMemoReport(String fromDate, String toDate);

    List<LrResponse> getAllLrOfMemoByDriver(UUID id);

    PaginatedResponse<MemoResponse> getAllMemosByDriver(UUID id, int page, int size);

    List<MemoStatementReport> getMemoStatementReportByStartAndEndDateAndVehicle(String startDate, String endDate, String vehicle);

    int getAllMemosLrsByAppUserId(UUID id);
    int getAllMemosLrsByAppUserIdAndLrDeliveryStatus(UUID id, Boolean status);

    Boolean updateMemoByDriver();

}

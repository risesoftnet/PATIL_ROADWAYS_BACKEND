package com.patilroadwaysbackend.services.impl;

import com.patilroadwaysbackend.modals.*;
import com.patilroadwaysbackend.modals.reponses.*;
import com.patilroadwaysbackend.modals.requesetDtos.AppUserDto;
import com.patilroadwaysbackend.modals.requesetDtos.MemoRequestDto;
import com.patilroadwaysbackend.modals.requesetDtos.PartyDto;
import com.patilroadwaysbackend.modals.requesetDtos.TruckDto;
import com.patilroadwaysbackend.repositories.*;
import com.patilroadwaysbackend.services.MemoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.JoinType;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@AllArgsConstructor
public class MemoServiceImpl implements MemoService {

    private final PaginationResponseImpl paginationResponse;
    private final MemoRepository memoRepository;
    private final TruckRepository truckRepository;
    private final LrInformationRepository lrInformationRepository;
    private final LrServiceImpl lrService;
    private final AppUserRepository appUserRepository;
    private final DriverCreditRepository driverCreditRepository;
    private static final Object memoLock = new Object();

    @Transactional
    @Override
    public MemoResponse createMemo(MemoRequestDto memoRequestDto) throws Exception {
        // Create and populate Memo object
        Memo memo = new Memo();

        synchronized (memoLock) {
            memo.setMemoNumber(lrService.generateNextLrNumber(memoRepository.findLatestMemoNumber(), "M"));
        }

        Memo memoByTruckIdAndDate = memoRepository.getMemoByTruckIdAndDate(memoRequestDto.getTruckId(), memoRequestDto.getDate());
        if (memoByTruckIdAndDate != null) {
            return null;
        } else {
            memo.setDate(memoRequestDto.getDate());
            memo.setTotalMemoFreight(memoRequestDto.getTotalMemoFreight());
            memo.setCommissionPercentage(memoRequestDto.getCommissionPercentage());
            memo.setCommissionAmount(memoRequestDto.getTotalMemoFreight() * memoRequestDto.getCommissionPercentage() / 100);
            memo.setCrossAmount(memoRequestDto.getCrossAmount());
            memo.setDriverCommissionDiff(memoRequestDto.getDriverCreditDto().getCommisionDifference());
            memo.setBiltyCharges(memoRequestDto.getBiltyCharges());
            memo.setOtherCharges(memoRequestDto.getOtherCharges());
            memo.setPaidLrAmount(memoRequestDto.getPaidLrAmount());
            memo.setTbbAmount(memoRequestDto.getTbbAmount());
            memo.setLoadingCharges(memoRequestDto.getLoadingCharges());
            memo.setGrossAmount(memoRequestDto.getGrossAmount());
            memo.setDriverPaidAmount(memoRequestDto.getDriverPaidAmount());
            memo.setCarryForwardAmount(memoRequestDto.getCarryForwardAmount());
            memo.setNetBalance(memoRequestDto.getNetBalance());

            AppUser appUser = appUserRepository.getMyUserById(memoRequestDto.getDriverId())
                    .orElseThrow(() -> new EntityNotFoundException("Driver not found with ID: " + memoRequestDto.getDriverId()));

            List<Memo> memoList = memoRepository.getMemoByAppUser_Id(appUser.getId());
            if (!memoList.isEmpty()) {
                Memo memo1 = memoList.get(0);
                memo1.setIsMemoLock(true);
                memoRepository.save(memo1);
            }
            // Set associated AppUser (Driver) and Truck
            memo.setAppUser(appUser);
            memo.setTruck(truckRepository.findById(memoRequestDto.getTruckId())
                    .orElseThrow(() -> new EntityNotFoundException("Truck not found with ID: " + memoRequestDto.getTruckId())));

            List<LrInformation> allById = lrInformationRepository.findAllById(memoRequestDto.getLrInformationIds());

            // Set associated LR Information
            memo.setLrInformationList(allById);
            allById.forEach(l -> {
                l.setIsLrAddedToMemo(true);
            });
            lrInformationRepository.saveAll(allById);

            DriverCredit driverOrUpdate = createDriverOrUpdate(memoRequestDto);
            Memo save = memoRepository.save(memo);

            driverCreditRepository.save(driverOrUpdate);

            // Save Memo

            return memoResponse(save);
        }
    }

    private DriverCredit createDriverOrUpdate(MemoRequestDto dto) {

        DriverCredit driverCredit = driverCreditRepository
                .findByDriverId(dto.getDriverCreditDto().getDriverId())
                .orElse(new DriverCredit());

//        List<Memo> memoList = memoRepository.getMemoByAppUser_Id(dto.getDriverCreditDto().getDriverId());
//        int memoCount = memoList.size();
//        double previousBalance;

//        if (memoCount == 0) {
//            previousBalance = dto.getDriverCreditDto().getNetBalance();
//        } else if (memoCount == 1) {
//            previousBalance = driverCredit.getNetBalance() != null
//                    ? driverCredit.getNetBalance()
//                    : 0.0;
//        } else {
//            previousBalance = driverCredit.getNetBalance() != null
//                    ? driverCredit.getNetBalance()
//                    : 0.0;
//        }

        double adjustment = dto.getDriverCreditDto().getCommisionDifference() != null
                ? dto.getDriverCreditDto().getCommisionDifference()
                : 0.0;

        driverCredit.setCarryForwardAmount(dto.getDriverCreditDto().getNetBalance());
        driverCredit.setCommisionDifference(adjustment);
        driverCredit.setNetBalance(dto.getNetBalance());

        driverCredit.setDriver(
                appUserRepository.getMyUserById(dto.getDriverCreditDto().getDriverId())
                        .orElseThrow(() -> new RuntimeException("Driver not found"))
        );
        return driverCredit;
    }

    @Transactional
    @Override
    public Boolean updateMemo(MemoRequestDto memoRequestDto) {

        Memo memo = memoRepository.findById(memoRequestDto.getId())
                .orElseThrow(() -> new RuntimeException("Memo not found"));

        double oldGross = memo.getGrossAmount() != null ? memo.getGrossAmount() : 0.0;
        double oldPaid = memo.getDriverPaidAmount() != null ? memo.getDriverPaidAmount() : 0.0;
        double oldCommissionDiff = memo.getAppUser().getDriverCredit().getCommisionDifference() != null ? memo.getAppUser().getDriverCredit().getCommisionDifference() : 0.0;
        double oldNetBalance = memo.getAppUser().getDriverCredit().getNetBalance() != null ? memo.getAppUser().getDriverCredit().getNetBalance() : 0.0;

        memo.setDate(memoRequestDto.getDate());
        memo.setTotalMemoFreight(memoRequestDto.getTotalMemoFreight());
        memo.setCommissionAmount(memoRequestDto.getCommissionAmount());
        memo.setCommissionPercentage(memoRequestDto.getCommissionPercentage());
        memo.setCrossAmount(memoRequestDto.getCrossAmount());
        memo.setDriverCommissionDiff(memoRequestDto.getDriverCreditDto().getCommisionDifference());
        memo.setBiltyCharges(memoRequestDto.getBiltyCharges());
        memo.setOtherCharges(memoRequestDto.getOtherCharges());
        memo.setPaidLrAmount(memoRequestDto.getPaidLrAmount());
        memo.setTbbAmount(memoRequestDto.getTbbAmount());
        memo.setLoadingCharges(memoRequestDto.getLoadingCharges());
        memo.setGrossAmount(memoRequestDto.getGrossAmount());
        memo.setDriverPaidAmount(memoRequestDto.getDriverPaidAmount());
        memo.setCarryForwardAmount(memoRequestDto.getCarryForwardAmount());
        memo.setNetBalance(memoRequestDto.getNetBalance());

        memo.setTruck(
                truckRepository.findById(memoRequestDto.getTruckId())
                        .orElseThrow(() -> new RuntimeException("Truck not found"))
        );

        memo.setAppUser(
                appUserRepository.getMyUserById(memoRequestDto.getDriverId())
                        .orElseThrow(() -> new RuntimeException("Driver not found"))
        );

        List<LrInformation> existingLrs = memo.getLrInformationList();

        List<UUID> existingLrIds = existingLrs.stream()
                .map(LrInformation::getId)
                .toList();

        List<UUID> newLrIds = memoRequestDto.getLrInformationIds();

        List<UUID> removedLrIds = existingLrIds.stream()
                .filter(id -> !newLrIds.contains(id))
                .toList();

        existingLrs.removeIf(lr -> removedLrIds.contains(lr.getId()));

        for (UUID removedId : removedLrIds) {
            LrInformation lr = lrInformationRepository.findById(removedId)
                    .orElseThrow(() -> new RuntimeException("LR Information not found: " + removedId));

            lr.setIsLrAddedToMemo(false);
            lrInformationRepository.save(lr);
        }

        for (UUID lrId : newLrIds) {
            if (!existingLrIds.contains(lrId)) {
                LrInformation lr = lrInformationRepository.findById(lrId)
                        .orElseThrow(() -> new RuntimeException("LR Information not found: " + lrId));

                lr.setIsLrAddedToMemo(true);
                existingLrs.add(lr);
            }
        }

        memoRepository.save(memo);

        DriverCredit driverCredit = driverCreditRepository
                .findByDriverId(memoRequestDto.getDriverId())
                .orElseThrow(() -> new RuntimeException("Driver credit not found"));

        double newGross = memoRequestDto.getGrossAmount() != null ? memoRequestDto.getGrossAmount() : 0.0;
        double newPaid = memoRequestDto.getDriverPaidAmount() != null ? memoRequestDto.getDriverPaidAmount() : 0.0;
        double newCommissionDiff = memoRequestDto.getDriverCreditDto().getCommisionDifference() != null ? memoRequestDto.getDriverCreditDto().getCommisionDifference() : 0.0;
        double newNetBalance = memoRequestDto.getDriverCreditDto().getNetBalance() != null ? memoRequestDto.getDriverCreditDto().getNetBalance() : 0.0;

        double grossDiff = newGross - oldGross;
        double paidDiff = newPaid - oldPaid;
        double commDiff = newCommissionDiff - oldCommissionDiff;
        double netBalance = newNetBalance - oldNetBalance;

        System.out.println(newNetBalance);

        double updatedBalance = newNetBalance + grossDiff - paidDiff - commDiff;

        driverCredit.setNetBalance(updatedBalance);

        double adjustment = memoRequestDto.getDriverCreditDto() != null &&
                memoRequestDto.getDriverCreditDto().getCommisionDifference() != null
                ? memoRequestDto.getDriverCreditDto().getCommisionDifference()
                : 0.0;

        driverCredit.setCommisionDifference(adjustment);
        driverCredit.setCarryForwardAmount(updatedBalance);
        driverCreditRepository.save(driverCredit);

        return true;
    }

    /**
     * Convert Memo to MemoResponse
     * @param memo
     * @return MemoResponse
     */
    public MemoResponse memoResponse(Memo memo) {
        MemoResponse memoResponse = new MemoResponse();
        memoResponse.setId(memo.getId());
        memoResponse.setDate(memo.getDate());
        memoResponse.setMemoNo(memo.getMemoNumber());
        memoResponse.setTotalMemoFreight(memo.getTotalMemoFreight());
        memoResponse.setCommissionPercentage(memo.getCommissionPercentage());
        memoResponse.setCommissionAmount(memo.getCommissionAmount());
        memoResponse.setDriverCommissionDiff(memo.getDriverCommissionDiff());
        memoResponse.setCrossAmount(memo.getCrossAmount());
        memoResponse.setBiltyCharges(memo.getBiltyCharges());
        memoResponse.setOtherCharges(memo.getOtherCharges());
        memoResponse.setPaidLrAmount(memo.getPaidLrAmount());
        memoResponse.setTbbAmount(memo.getTbbAmount());
        memoResponse.setLoadingCharges(memo.getLoadingCharges());
        memoResponse.setGrossAmount(memo.getGrossAmount());
        memoResponse.setDriverPaidAmount(memo.getDriverPaidAmount());
        memoResponse.setCarryForwardAmount(memo.getCarryForwardAmount());
        memoResponse.setNetBalance(memo.getNetBalance());
        memoResponse.setIsMemoLock(memo.getIsMemoLock());

        AppUserDto userDto = new AppUserDto();

        AppUser appUser = memo.getAppUser();
        userDto.setId(appUser.getId());
        userDto.setFullName(appUser.getFullName());
        userDto.setUsername(appUser.getUsername());
        userDto.setContact(appUser.getContact());
        userDto.setAddress(appUser.getAddress());
        userDto.setLicenseNumber(appUser.getLicenseNumber());
        userDto.setImageUrl(appUser.getImageUrl());

        DriverCreditAccountResponse driverCredit = userDto.getDriverCreditAccountResponse();

        DriverCredit driverCreditEntity = memo.getAppUser().getDriverCredit();

        if (driverCreditEntity != null) {
            DriverCreditAccountResponse driverCreditAccount = new DriverCreditAccountResponse();

            driverCreditAccount.setId(driverCreditEntity.getId());
            driverCreditAccount.setCarryForwardAmount(driverCreditEntity.getCarryForwardAmount());
            driverCreditAccount.setCommisionDifference(driverCreditEntity.getCommisionDifference());
            driverCreditAccount.setNetBalance(driverCreditEntity.getNetBalance());

            userDto.setDriverCreditAccountResponse(driverCreditAccount);
        }


        memoResponse.setDriver(userDto);

        Truck truck = memo.getTruck();

        if (truck != null) {
            TruckDto truckDto = new TruckDto();
            truckDto.setId(truck.getId());
            truckDto.setTruckNumber(truck.getTruckNumber());
            truckDto.setCapacity(truck.getCapacity());
            truckDto.setName(truck.getName());
            truckDto.setOwnerName(truck.getOwnerName());
            truckDto.setOwnerContact(truck.getOwnerContact());
            memoResponse.setTruck(truckDto);
        }


        memoResponse.setLr(
                memo.getLrInformationList().stream()
                        .map(lrService::getLrResponse)
                        .toList()
        );

        return memoResponse;
    }

    @Override
    public MemoResponse getMemoById(UUID id) {
        return memoRepository.findById(id)
                .map(this::memoResponse)
                .orElseThrow(() -> new RuntimeException("Memo not found"));
    }

    @Override
    public MemoResponse getMemoByMemoNo(String memoNo) {
        Memo memoByMemoNumber = memoRepository.getMemoByMemoNumber(memoNo);
        return memoResponse(memoByMemoNumber);
    }

    @Override
    public MemoResponse getMemoByLrNumber(String lrNumber) {

        // 1. Get LR
        LrInformation lr = lrInformationRepository.getLrInformationByLrNumber(lrNumber);

        // If LR not found → return null
        if (lr == null) {
            return null;
        }

        // 2. Find memo containing this LR
        Memo memo = memoRepository.findAll().stream()
                .filter(m -> m.getLrInformationList() != null)
                .filter(m -> m.getLrInformationList().stream()
                        .anyMatch(l -> l != null && lr.getId().equals(l.getId())))
                .findFirst()
                .orElse(null); // <── return null if memo not found

        // 3. If memo is still null → return null
        if (memo == null) {
            return null;
        }

        // 4. Return memo response
        return memoResponse(memo);
    }

    @Override
    public MemoResponse getMemoByDriverIdAndDate(UUID id, String date) {
        Memo memoByAppUserIdAndDate = memoRepository.getMemoByAppUserIdAndDate(id, date);
        if (memoByAppUserIdAndDate == null) {
            return null;
        }
        return memoResponse(memoByAppUserIdAndDate);
    }

    @Override
    public MemoResponse getMemoByVehicleIdAndDate(UUID id, String date) {
        Memo memoByTruckIdAndDate = memoRepository.getMemoByTruckIdAndDate(id, date);
        if (memoByTruckIdAndDate == null) {
            return null;
        }
        return memoResponse(memoByTruckIdAndDate);
    }


    @Override
    public Boolean deleteMemoById(UUID id) {
        return memoRepository.findById(id).map(memo -> {
            memoRepository.delete(memo);
            return true;
        }).orElse(false);
    }

    @Override
    public PaginatedResponse<MemoResponse> getAllMemos(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "memoNumber"));
        Page<Memo> memos = memoRepository.findAll(pageable);
        List<MemoResponse> memoResponseList = memos.getContent().stream()
                .map(this::memoResponse)
                .toList();
        return paginationResponse.buildPaginatedResponse(memoResponseList, memos);
    }


    @Override
    public PaginatedResponse<MemoResponse> getAllMemosByDriver(UUID id, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Memo> memos = memoRepository.findAllByAppUserId(pageable, id);
        List<MemoResponse> memoResponseList = memos.getContent().stream()
                .map(this::memoResponse)
                .toList();

        return paginationResponse.buildPaginatedResponse(memoResponseList, memos);
    }

    @Override
    public List<MemoResponse> search(String keyword) {
        Specification<Memo> memoSpecification = (root, query, criteriaBuilder) -> {
            jakarta.persistence.criteria.Join<Object, Object> appUser = root.join("appUser", JoinType.LEFT);
            jakarta.persistence.criteria.Join<Object, Object> truck = root.join("truck", JoinType.LEFT);
            jakarta.persistence.criteria.Join<Object, Object> lrInformation = root.join("lrInformationList", JoinType.LEFT);

            String likePattern = "%" + keyword.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("memoNumber")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("date")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(appUser.get("fullName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(truck.get("truckNumber")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(truck.get("ownerName")), likePattern),

                    criteriaBuilder.like(criteriaBuilder.lower(lrInformation.get("lrNumber")), likePattern)

            );
        };
        return memoRepository.findAll(memoSpecification).stream()
                .map(this::memoResponse)
                .toList();
    }

    @Override
    public PaginatedResponse<MemoResponse> getMemoByDriver(UUID driverId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Memo> memos = memoRepository.findByAppUserId(driverId, pageable);
        List<MemoResponse> memoResponseList = memos.getContent().stream()
                .map(this::memoResponse)
                .toList();
        return paginationResponse.buildPaginatedResponse(memoResponseList, memos);
    }

    @Override
    public List<MemoResponse> getMemosByDates(String fromDate, String toDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime from = LocalDateTime.parse(fromDate + " 00:00:00", formatter);
        LocalDateTime to = LocalDateTime.parse(toDate + " 23:59:59", formatter);
        return memoRepository.findByCreatedAtBetween(from, to).stream()
                .map(this::memoResponse)
                .toList();
    }

    @Override
    public String getLatestMemoNumber() {
        String latestMemoNumber = memoRepository.findLatestMemoNumber();
        return lrService.generateNextLrNumber(latestMemoNumber, "M");
    }

    @Override
    public List<MemoReportResponse> generateMemoReport(String fromDate, String toDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime from = LocalDateTime.parse(fromDate + " 00:00:00", formatter);
        LocalDateTime to = LocalDateTime.parse(toDate + " 23:59:59", formatter);

        // Fetch memos in date range
        List<Memo> memoList = memoRepository.findByCreatedAtBetween(from, to);

        // Map each Memo to MemoReportResponse
        return memoList.stream()
                .map(memo -> {
                    MemoReportResponse reportResponse = new MemoReportResponse();
                    reportResponse.setMemoId(memo.getId());
                    reportResponse.setMemoNumber(memo.getMemoNumber());
                    reportResponse.setMemoDate(memo.getDate());
                    reportResponse.setTruckNumber(memo.getTruck().getTruckNumber());
                    reportResponse.setLrCount(memo.getLrInformationList().size());

                    int totalQuantity = 0;
                    double totalGrandTotal = 0.0;

                    for (LrInformation lr : memo.getLrInformationList()) {
                        totalGrandTotal += lr.getGrandTotal() != null ? lr.getGrandTotal() : 0.0;
                        for (LrItems lrItem : lr.getLrItems()) {
                            totalQuantity += lrItem.getQuantity() != null ? lrItem.getQuantity() : 0;
                        }
                    }

                    // Fill calculated values
                    reportResponse.setQuantity(totalQuantity);
                    reportResponse.setFreight(memo.getTotalMemoFreight());
                    reportResponse.setCrossFreight(memo.getCrossAmount());
                    reportResponse.setTotal(totalGrandTotal);
                    reportResponse.setCommission(memo.getCommissionAmount());
                    reportResponse.setTBB(memo.getTbbAmount());
                    reportResponse.setPaid(memo.getPaidLrAmount());
                    reportResponse.setExtraFreight(memo.getOtherCharges() != null ? memo.getOtherCharges() : 0.0);
                    reportResponse.setDriverPending(memo.getAppUser().getDriverCredit().getCarryForwardAmount());
                    reportResponse.setDriverPaid(memo.getDriverPaidAmount() != null ? memo.getDriverPaidAmount() : 0.0);
                    reportResponse.setDriverRemaining(memo.getAppUser().getDriverCredit().getNetBalance());

                    return reportResponse;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<LrResponse> getAllLrOfMemoByDriver(UUID id) {
        List<Memo> memos = memoRepository.findByAppUserIdOrderByCreatedAtDesc(id);

        return memos.stream()
                .flatMap(m -> m.getLrInformationList().stream())
                .map(lrService::getLrResponse)
                .toList();
    }


    @Override
    public List<MemoStatementReport> getMemoStatementReportByStartAndEndDateAndVehicle(String startDate, String endDate, String vehicle) {

        Stream<Memo> memoStream = memoRepository.findAll().stream()
                .filter(memo -> memo.getDate().compareTo(startDate) >= 0 &&
                        memo.getDate().compareTo(endDate) <= 0);

        if (!"ALL_VEHICLES".equalsIgnoreCase(vehicle)) {
            memoStream = memoStream.filter(memo -> vehicle.equalsIgnoreCase(memo.getTruck().getTruckNumber()));
        }

        List<Memo> allMemos = memoStream.toList();

        List<MemoStatementReport> memoStatementReports = new ArrayList<>();
        allMemos.forEach(m -> {
            MemoResponse memoResponse = memoResponse(m);
            MemoStatementReport memoStatementReport = new MemoStatementReport();
            memoStatementReport.setMemoNumber(memoResponse.getMemoNo());
            memoStatementReport.setDate(memoResponse.getDate());
            memoStatementReport.setTruckNumber(memoResponse.getTruck().getTruckNumber());
            memoStatementReport.setTotalLrs(memoResponse.getLr().size());

            int totalQuantity = memoResponse.getLr().stream()
                    .flatMap(lr -> lr.getItems().stream())
                    .mapToInt(LrItemResponse::getQuantity)
                    .sum();
            memoStatementReport.setTotalQuantity(totalQuantity);

            memoStatementReport.setFreight(memoResponse.getTotalMemoFreight());
            memoStatementReport.setCommissionAmount(memoResponse.getCommissionAmount());
            memoStatementReport.setCrossFreight(memoResponse.getCrossAmount());
            memoStatementReport.setTbbAmount(memoResponse.getTbbAmount());
            memoStatementReport.setPaidAmount(memoResponse.getPaidLrAmount());
            memoStatementReport.setHamaliCharges(memoResponse.getLoadingCharges());
            memoStatementReport.setGrossAmount(memoResponse.getGrossAmount());
            memoStatementReport.setPaidByDriver(memoResponse.getDriverPaidAmount());
            memoStatementReport.setCarryForwardBalance(memoResponse.getCarryForwardAmount());
            memoStatementReport.setNetAmount(memoResponse.getNetBalance());
            memoStatementReports.add(memoStatementReport);
        });

        return memoStatementReports;
    }


    @Override
    public int getAllMemosLrsByAppUserId(UUID id) {
        List<Memo> all = memoRepository.findAll();
        List<LrInformation> list = all.stream()
                .filter(d -> id.equals(d.getAppUser().getId()))
                .flatMap(lr -> lr.getLrInformationList().stream()).toList();
        return list.size();
    }

    @Override
    public int getAllMemosLrsByAppUserIdAndLrDeliveryStatus(UUID id, Boolean status) {
        List<Memo> all = memoRepository.findAll();
        List<LrInformation> list = all.stream()
                .filter(d -> id.equals(d.getAppUser().getId()))
                .flatMap(lr -> lr.getLrInformationList().stream().filter(s -> status.equals(s.getIsLrDelivered()))).toList();
        return list.size();
    }

    @Override
    @Transactional
    public Boolean updateMemoByDriver() {

        List<AppUser> userList = appUserRepository.findAll()
                .stream()
                .filter(a -> a.getRole().getRoleName().equalsIgnoreCase("DRIVER"))
                .toList();

        userList.forEach(user -> {

            DriverCredit driverCredit = user.getDriverCredit();

            //Get sorted memos
            List<Memo> memoList = memoRepository
                    .findByAppUserIdOrderByCreatedAtAscIdAsc(user.getId());

            double carryForward = 0.0;

            for (Memo memo : memoList) {

                memo.setCarryForwardAmount(carryForward);
                Memo save = memoRepository.save(memo);

                double gross = getSafe(save.getGrossAmount());
                double paid = getSafe(save.getDriverPaidAmount());
                double commission = getSafe(save.getDriverCommissionDiff());

                double netBalance = (gross) + (save.getCarryForwardAmount())  - (paid) - (commission);

                System.out.println(save.getMemoNumber()+":-> "+gross +" + "+save.getCarryForwardAmount()+" - "+paid+" -  "+commission+" = "+netBalance);
                System.out.println(save.getMemoNumber()+" "+save.getAppUser().getFullName()+" "+netBalance);

                save.setNetBalance(netBalance);

                carryForward = netBalance;
            }

            // Save all memos once
            memoRepository.saveAll(memoList);

            // Update DriverCredit ONCE
            if (driverCredit != null) {
                driverCredit.setCarryForwardAmount(carryForward);
                driverCredit.setNetBalance(carryForward);
                driverCreditRepository.save(driverCredit);
            }
            System.out.println("---------------------------------------------------------------");
        });

        return true;
    }

    private double getSafe(Double value) {
        return value != null ? value : 0.0;
    }
    
}

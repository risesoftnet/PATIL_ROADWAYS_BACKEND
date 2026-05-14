package com.patilroadwaysbackend.services.impl;

import com.patilroadwaysbackend.modals.*;
import com.patilroadwaysbackend.modals.reponses.*;
import com.patilroadwaysbackend.modals.requesetDtos.AppUserDto;
import com.patilroadwaysbackend.modals.requesetDtos.LrRequest;
import com.patilroadwaysbackend.modals.requesetDtos.PartyDto;
import com.patilroadwaysbackend.modals.requesetDtos.TruckDto;
import com.patilroadwaysbackend.repositories.*;
import com.patilroadwaysbackend.services.LrService;
import jakarta.persistence.criteria.JoinType;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class LrServiceImpl implements LrService {

    private final LrInformationRepository lrInformationRepository;
    private final PartyRepository partyRepository;
    private final TruckRepository vehicleRepository;
    private final AppUserRepository appUserRepository;
    private final ItemRepository itemRepository;
    private final LrItemRepository lrItemRepository;
    private final PaginationResponseImpl paginationResponse;
    private final PartyServiceImpl partyService;

    private static final Object lrLock = new Object();

    @Transactional
    @Override
    public LrResponse createLr(LrRequest lrRequest) {
        LrInformation lrInformation = new LrInformation();

        synchronized (lrLock) {
            String lastLrNumber = lrInformationRepository.findLastLrNumber(); // e.g. Lr100099
            String nextLrNumber = generateNextLrNumber(lastLrNumber, "LR");
            lrInformation.setLrNumber(nextLrNumber);
        }

        // Create new LrInformation object
        lrInformation.setDate(lrRequest.getDate());
        lrInformation.setTime(lrRequest.getTime());
        lrInformation.setLabourCharges(lrRequest.getLabourCharges());
        lrInformation.setItemsTotalAmount(lrRequest.getItemsTotalAmount());
        lrInformation.setCrossFreight(lrRequest.getCrossFreight());
        lrInformation.setPaymentMode(lrRequest.getPaymentMode());
        lrInformation.setGrandTotal(lrRequest.getGrandTotal());

        if (lrRequest.getVehicleId() != null) {
            lrInformation.setVehicle(vehicleRepository.findById(lrRequest.getVehicleId()).orElseThrow(() -> new RuntimeException("Vehicle not found with id: " + lrRequest.getVehicleId())));
        }
        if (lrRequest.getDriverId() != null) {
            lrInformation.setDriver(appUserRepository.findById(lrRequest.getDriverId()).orElseThrow(() -> new RuntimeException("Driver not found with id: " + lrRequest.getDriverId())));
        }
        lrInformation.setConsignee(
                partyRepository.findById(lrRequest.getConsigneeId())
                        .orElseThrow(() -> new RuntimeException("Consignee not found with id: " + lrRequest.getConsigneeId()))
        );
        lrInformation.setConsignor(
                partyRepository.findById(lrRequest.getConsignorId())
                        .orElseThrow(() -> new RuntimeException("Consignor not found with id: " + lrRequest.getConsignorId()))
        );

        // Save and return
        LrInformation saved = lrInformationRepository.save(lrInformation);

        List<LrItems> lrItemsList = lrRequest.getItems().stream().map(items -> {

            LrItems lrItems = new LrItems();
            lrItems.setQuantity(items.getQuantity());
            lrItems.setWeight(items.getWeight());
            lrItems.setFreightRate(items.getFreightRate());

            Item item;
            if (items.getItem() != null) {
                Optional<Item> byId = itemRepository.findByItemName(items.getItem());
                if (byId.isPresent()) {
                    item = byId.get();
                } else {
                    item = new Item();
                    item.setItemName(items.getItem());
                    item.setItemPrice(items.getRate());
                    item = itemRepository.save(item); // save new item
                }
                lrItems.setItem(item);
            }

            lrItems.setLrInformation(lrInformation);

            return lrItems;

        }).toList();

        List<LrItems> lrItems = lrItemRepository.saveAll(lrItemsList);
        saved.setLrItems(lrItems);
        return getLrResponse(saved);
    }

    @Override
    @Transactional
    public String latestLrNumber() {
        String lastLrNumber = lrInformationRepository.findLastLrNumber();
        return generateNextLrNumber(lastLrNumber, "LR");
    }


    public String generateNextLrNumber(String lastLrNumber, String PREFIX) {
        int START_NUMBER = 1000001;

        if (lastLrNumber == null || lastLrNumber.isEmpty()) {
            return PREFIX + START_NUMBER;
        }

        // Remove prefix and parse the number
        int lastNumber = Integer.parseInt(lastLrNumber.replace(PREFIX, ""));
        int nextNumber = lastNumber + 1;

        return PREFIX + nextNumber;
    }


    /**
     * Map LrInformation to LrResponse.
     * param "LrInformation" lrInformation.
     * return
     */
    public LrResponse getLrResponse(LrInformation lrInformation) {
        // Map LrInformation to LrResponse
        if(lrInformation ==null){
            return null;
        }
        LrResponse lrResponse = new LrResponse();
        lrResponse.setId(lrInformation.getId());
        lrResponse.setLrNumber(lrInformation.getLrNumber());
        lrResponse.setDate(lrInformation.getDate());
        lrResponse.setLabourCharges(lrInformation.getLabourCharges());
        lrResponse.setTime(lrInformation.getTime());
        lrResponse.setItemsTotalAmount(lrInformation.getItemsTotalAmount());
        lrResponse.setCrossFreight(lrInformation.getCrossFreight());
        lrResponse.setPaymentMode(lrInformation.getPaymentMode());
        lrResponse.setGrandTotal(lrInformation.getGrandTotal());
        lrResponse.setIsLrAddedToMemo(lrInformation.getIsLrAddedToMemo());
        lrResponse.setIsLrDelivered(lrInformation.getIsLrDelivered());

        // Map consignee
        Party consignee = lrInformation.getConsignee();
        PartyDto partyDto = new PartyDto();
        partyDto.setId(consignee.getId());
        partyDto.setName(consignee.getName());
        partyDto.setAddress(consignee.getAddress());
        partyDto.setContact(consignee.getContact());
        partyDto.setPartyCode(consignee.getPartyCode());
        partyDto.setPartType(consignee.getPartType());

        lrResponse.setConsignee(partyDto);

        Truck truck = lrInformation.getVehicle();
        if (truck != null) {
            TruckDto truckDto = new TruckDto();
            truckDto.setId(truck.getId());
            truckDto.setName(truck.getName());
            truckDto.setTruckNumber(truck.getTruckNumber());
            truckDto.setCapacity(truck.getCapacity());
            truckDto.setOwnerContact(truck.getOwnerContact());
            truckDto.setOwnerName(truck.getOwnerName());
            truckDto.setIsAvailable(truckDto.getIsAvailable());
            lrResponse.setTruckDto(truckDto);
        }

        AppUser driver = lrInformation.getDriver();
        if(driver != null){
            AppUserDto appUserDto = new AppUserDto();
            appUserDto.setId(driver.getId());
            appUserDto.setFullName(driver.getFullName());
            lrResponse.setDriverId(appUserDto);
        }

        // Map consignor
        Party consignor = lrInformation.getConsignor();
        PartyDto consignorDto = new PartyDto();
        consignorDto.setId(consignor.getId());
        consignorDto.setName(consignor.getName());
        consignorDto.setAddress(consignor.getAddress());
        consignorDto.setContact(consignor.getContact());
        consignorDto.setPartyCode(consignor.getPartyCode());
        consignorDto.setPartType(consignor.getPartType());

        lrResponse.setConsignor(consignorDto);

        lrResponse.setItems(lrInformation.getLrItems().stream()
                .map(lrItems -> {
                    LrItemResponse response = new LrItemResponse();
                    response.setLrItemId(lrItems.getId());
                    response.setQuantity(lrItems.getQuantity());
                    response.setWeight(lrItems.getWeight());
                    response.setFreightRate(lrItems.getFreightRate());

                    Item item = lrItems.getItem();
                    response.setItem(item.getItemName());
                    response.setItemId(item.getId());
                    return response;
                }).toList());

        return lrResponse;
    }

    public LrInformation getLrRequest(LrResponse lrResponse) {

        LrInformation lrInformation = new LrInformation();
        lrInformation.setId(lrResponse.getId());
        lrInformation.setLrNumber(lrResponse.getLrNumber());
        lrInformation.setDate(lrResponse.getDate());
        lrInformation.setLabourCharges(lrResponse.getLabourCharges());
        lrInformation.setTime(lrResponse.getTime());
        lrInformation.setItemsTotalAmount(lrResponse.getItemsTotalAmount());
        lrInformation.setCrossFreight(lrResponse.getCrossFreight());
        lrInformation.setPaymentMode(lrResponse.getPaymentMode());
        lrInformation.setGrandTotal(lrResponse.getGrandTotal());
        lrInformation.setIsLrAddedToMemo(lrResponse.getIsLrAddedToMemo());
        lrInformation.setIsLrDelivered(lrResponse.getIsLrDelivered());


        // Convert consignee
        PartyDto cons = lrResponse.getConsignee();
        Party consignee = new Party();
        consignee.setId(cons.getId());
        consignee.setName(cons.getName());
        consignee.setAddress(cons.getAddress());
        consignee.setContact(cons.getContact());
        consignee.setPartyCode(cons.getPartyCode());
        consignee.setPartType(cons.getPartType());
        lrInformation.setConsignee(consignee);

        // Convert consignor
        PartyDto conr = lrResponse.getConsignor();
        Party consignor = new Party();
        consignor.setId(conr.getId());
        consignor.setName(conr.getName());
        consignor.setAddress(conr.getAddress());
        consignor.setContact(conr.getContact());
        consignor.setPartyCode(conr.getPartyCode());
        consignor.setPartType(conr.getPartType());
        lrInformation.setConsignor(consignor);

        // Items
        lrInformation.setLrItems(
                lrResponse.getItems().stream().map(
                                dto -> {
                                    LrItems li = new LrItems();
                                    li.setId(dto.getLrItemId());
                                    li.setQuantity(dto.getQuantity());
                                    li.setWeight(dto.getWeight());
                                    li.setFreightRate(dto.getFreightRate());

                                    Item item = new Item();
                                    item.setId(dto.getItemId());
                                    item.setItemName(dto.getItem());
                                    li.setItem(item);

                                    li.setLrInformation(lrInformation);

                                    return li;
                                })
                        .toList()
        );

        return lrInformation;
    }

    @Override
    public LrResponse getLrById(UUID id) {
        return getLrResponse(lrInformationRepository.findById(id).orElseThrow(() -> new RuntimeException("LR not found")));
    }

    @Transactional
    @Override
    public LrResponse updateLr(LrRequest lrRequest) {
        Optional<LrInformation> optionalLr = lrInformationRepository.findById(lrRequest.getId());
        if (optionalLr.isPresent()) {
            LrInformation lrInformation = optionalLr.get();
            // Update fields
            lrInformation.setDate(lrRequest.getDate());
            lrInformation.setItemsTotalAmount(lrRequest.getItemsTotalAmount());
            lrInformation.setLabourCharges(lrRequest.getLabourCharges());
            lrInformation.setCrossFreight(lrRequest.getCrossFreight());
            lrInformation.setPaymentMode(lrRequest.getPaymentMode());
            lrInformation.setGrandTotal(lrRequest.getGrandTotal());

            // Update consignee and consignor
            lrInformation.setConsignee(
                    partyRepository.findById(lrRequest.getConsigneeId())
                            .orElseThrow(() -> new RuntimeException("Consignee not found"))
            );

            if(lrRequest.getVehicleId()!=null){
                lrInformation.setVehicle(
                        vehicleRepository.findById(lrRequest.getVehicleId())
                                .orElseThrow(() -> new RuntimeException("Vehicle not found with id: " + lrRequest.getVehicleId()))
                );
            } else {
                lrInformation.setVehicle(null);
            }

            lrInformation.setConsignor(
                    partyRepository.findById(lrRequest.getConsignorId())
                            .orElseThrow(() -> new RuntimeException("Consignor not found"))
            );


            // Convert existing items to a Map for quick lookup
            Map<UUID, LrItems> existingItemsMap = lrInformation.getLrItems().stream()
                    .collect(Collectors.toMap(i -> i.getItem().getId(), i -> i));

            // Build the new/updated items list
            List<LrItems> updatedItems = lrRequest.getItems().stream()
                    .map(dto -> {
                        LrItems item = existingItemsMap.get(dto.getItemId());
                        if (item == null) {
                            // Create new item
                            item = new LrItems();
                            item.setQuantity(dto.getQuantity());
                            item.setWeight(dto.getWeight());
                            item.setFreightRate(dto.getFreightRate());

                            Item item1;
                            Optional<Item> byId = itemRepository.findByItemName(dto.getItem());
                            if (byId.isPresent()) {
                                item1 = byId.get();
                            } else {
                                item1 = new Item();
                                item1.setItemName(dto.getItem());
                                item1.setItemPrice(dto.getRate());
                                item1 = itemRepository.save(item1); // save new item
                            }
                            item.setItem(item1);

                            item.setLrInformation(lrInformation);
                        }
                        // Update values
                        item.setQuantity(dto.getQuantity());
                        item.setWeight(dto.getWeight());
                        item.setFreightRate(dto.getFreightRate());
                        return item;
                    }).toList();

            //  Remove orphaned items automatically (not in updated list)
            lrInformation.getLrItems().clear();
            lrInformation.getLrItems().addAll(updatedItems);

            // updated LR information
            LrInformation save = lrInformationRepository.save(lrInformation);
            return getLrResponse(save);
        } else {
            throw new RuntimeException("LR not found with id: " + lrRequest.getId());
        }
    }

    @Override
    public boolean deleteLr(UUID id) {
        if (lrInformationRepository.existsById(id)) {
            lrInformationRepository.deleteById(id);
            return true;
        } else {
            throw new RuntimeException("LR not found with id: " + id);
        }
    }

    @Override
    public PaginatedResponse<LrResponse> getAllLrs(int pageNo, int size) {
        Pageable pageable = PageRequest.of(
                pageNo,
                size,
                Sort.by(Sort.Direction.DESC, "lrNumber")
        );
        Page<LrInformation> all = lrInformationRepository.findAll(pageable);

        List<LrResponse> lrResponses = all.getContent().stream()
                .map(this::getLrResponse)
                .toList();

        return paginationResponse.buildPaginatedResponse(lrResponses, all);
    }


    @Override
    public List<LrResponse> search(String keyword) {
        Specification<LrInformation> specification = (root, query, criteriaBuilder) -> {

            jakarta.persistence.criteria.Join<Object, Object> consignee = root.join("consignee", JoinType.LEFT);
            jakarta.persistence.criteria.Join<Object, Object> consignor = root.join("consignor", JoinType.LEFT);

            String likePattern = "%" + keyword.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("lrNumber")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("paymentMode")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("date")), likePattern),

                    criteriaBuilder.like(criteriaBuilder.lower(consignee.get("name")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(consignee.get("partyCode")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(consignee.get("contact")), likePattern),

                    criteriaBuilder.like(criteriaBuilder.lower(consignor.get("name")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(consignor.get("contact")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(consignor.get("partyCode")), likePattern)
            );
        };

        return lrInformationRepository.findAll(specification).stream()
                .map(this::getLrResponse)
                .toList();
    }

    @Override
    public List<LrResponse> searchLrForMemo(String keyword) {
        Specification<LrInformation> specification = (root, query, criteriaBuilder) -> {

            jakarta.persistence.criteria.Join<Object, Object> consignee = root.join("consignee", JoinType.LEFT);
            jakarta.persistence.criteria.Join<Object, Object> consignor = root.join("consignor", JoinType.LEFT);

            String likePattern = "%" + keyword.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("lrNumber")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("paymentMode")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("date")), likePattern),

                    criteriaBuilder.like(criteriaBuilder.lower(consignee.get("name")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(consignee.get("partyCode")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(consignee.get("contact")), likePattern),

                    criteriaBuilder.like(criteriaBuilder.lower(consignor.get("name")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(consignor.get("contact")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(consignor.get("partyCode")), likePattern)
            );
        };

        return lrInformationRepository.findAll(specification).stream()
                .filter(f -> Boolean.FALSE.equals(f.getIsLrAddedToMemo())) // ← FIXED HERE
                .map(this::getLrResponse)
                .toList();
    }

    @Override
    public List<LrResponse> getAllTodayLrByTruckId(UUID truckId) {

        List<LrInformation> all = lrInformationRepository.findAll();
        String todayDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        return all.stream()
                // vehicle is not null and id matches
                .filter(lr -> lr.getVehicle() != null && truckId.equals(lr.getVehicle().getId()))

                // date matches
                .filter(lr -> todayDate.equals(lr.getDate()))

                // not added to memo (handle null safely)
                .filter(lr -> Boolean.FALSE.equals(lr.getIsLrAddedToMemo()))

                .map(this::getLrResponse)
                .toList();
    }


    @Override
    public LrResponse getLrByLrNumber(String lrNumber) {
        return getLrResponse(lrInformationRepository.getLrInformationByLrNumber(lrNumber));
    }

    @Override
    public List<StationWiseBookingResponse> getStationWiseBookingReport() {

        List<LrInformation> all = lrInformationRepository.findAll();

        return all.stream()
                .collect(Collectors.groupingBy(
                        lr -> lr.getConsignee().getAddress()   // <-- FIXED
                ))
                .entrySet()
                .stream()
                .map(entry -> {

                    String consigneeAddress = entry.getKey();
                    List<LrInformation> list = entry.getValue();

                    StationWiseBookingResponse res = new StationWiseBookingResponse();
                    res.setConsigneeAddress(consigneeAddress);
                    res.setTotalLrs(list.size());
                    res.setTotalPackageQty(
                            list.stream()
                                    .flatMap(lr -> lr.getLrItems().stream())
                                    .mapToInt(LrItems::getQuantity)
                                    .sum()
                    );

                    res.setTotalFreight(
                            list.stream()
                                    .flatMap(lr -> lr.getLrItems().stream())
                                    .mapToDouble(LrItems::getFreightRate)
                                    .sum()
                    );

                    return res;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<CrossingReport> getCrossingReportByStartAndEndDate(String startDate, String endDate) {

        List<LrInformation> all = lrInformationRepository.findAll();

        // Step 1: Generate CrossingReport rows (same as your current code)
        List<CrossingReport> flatList = all.stream()
                .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                        lr.getDate().compareTo(endDate) <= 0 &&
                        lr.getCrossFreight() != 0)
                .flatMap(lr -> lr.getLrItems().stream()
                        .map(item -> {
                            CrossingReport cr = new CrossingReport();

                            PartyDto consignee = partyService.partyResponse(lr.getConsignee());
                            PartyDto consignor = partyService.partyResponse(lr.getConsignor());

                            cr.setLrNumber(lr.getLrNumber());
                            cr.setDate(lr.getDate());
                            cr.setConsignee(consignee);
                            cr.setConsignor(consignor);
                            cr.setQuantity(item.getQuantity());
                            cr.setCrossFreight(lr.getCrossFreight());
                            return cr;
                        })
                )
                .toList();

        // Step 2: GROUP BY LR NUMBER
        return flatList.stream()
                .collect(Collectors.groupingBy(CrossingReport::getLrNumber))
                .entrySet()
                .stream()
                .map(entry -> {

                    String lrNumber = entry.getKey();
                    List<CrossingReport> rows = entry.getValue();

                    CrossingReport first = rows.get(0); // same LR -> same data

                    int totalQty = rows.stream().mapToInt(CrossingReport::getQuantity).sum();
                    double totalFreight = rows.stream().mapToDouble(CrossingReport::getCrossFreight).sum();

                    CrossingReport finalReport = new CrossingReport();
                    finalReport.setLrNumber(lrNumber);
                    finalReport.setDate(first.getDate());
                    finalReport.setConsignee(first.getConsignee());
                    finalReport.setConsignor(first.getConsignor());
                    finalReport.setQuantity(totalQty);
                    finalReport.setCrossFreight(totalFreight);

                    return finalReport;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<PaidReport> getPaidReportByStartAndEndDate(String startDate, String endDate) {
        List<LrInformation> all = lrInformationRepository.findAll();
        List<PaidReport> flatList = all.stream()
                .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                        lr.getDate().compareTo(endDate) <= 0)
                .filter(lr -> "PAID".equalsIgnoreCase(lr.getPaymentMode()))   // ✅ filter PAID LR only
                .flatMap(lr -> lr.getLrItems().stream()
                        .map(item -> {
                            PaidReport pd = new PaidReport();
                            PartyDto consignee = partyService.partyResponse(lr.getConsignee());
                            PartyDto consignor = partyService.partyResponse(lr.getConsignor());
                            pd.setLrNumber(lr.getLrNumber());
                            pd.setDate(lr.getDate());
                            pd.setConsignee(consignee);
                            pd.setConsignor(consignor);
                            pd.setQuantity(item.getQuantity());
                            pd.setFreight(lr.getItemsTotalAmount());
                            pd.setCrossFreight(lr.getCrossFreight());

                            return pd;
                        })
                )
                .toList();

        return flatList.stream()
                .collect(Collectors.groupingBy(PaidReport::getLrNumber))
                .entrySet()
                .stream()
                .map(entry -> {

                    String lrNumber = entry.getKey();
                    List<PaidReport> rows = entry.getValue();

                    PaidReport first = rows.get(0); // same LR -> same data

                    int totalQty = rows.stream().mapToInt(PaidReport::getQuantity).sum();

                    PaidReport finalReport = new PaidReport();
                    finalReport.setLrNumber(lrNumber);
                    finalReport.setDate(first.getDate());
                    finalReport.setConsignee(first.getConsignee());
                    finalReport.setConsignor(first.getConsignor());
                    finalReport.setQuantity(totalQty);
                    finalReport.setFreight(first.getFreight());
                    finalReport.setCrossFreight(first.getCrossFreight());

                    return finalReport;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<TbbReport> getTbbReportByPartyAndStartAndEndDate(UUID partyId, String startDate, String endDate) {
        List<LrInformation> all = lrInformationRepository.findAll();
        List<TbbReport> flatList = all.stream()
                .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                        lr.getDate().compareTo(endDate) <= 0)
                .filter(lr -> "TBB".equalsIgnoreCase(lr.getPaymentMode()))
                .filter(lr -> partyId.equals(lr.getConsignor().getId()))   // ✅ filter PAID LR only
                .flatMap(lr -> lr.getLrItems().stream()
                        .map(item -> {
                            TbbReport tbb = new TbbReport();
                            int totalQty = lr.getLrItems().stream().mapToInt(LrItems::getQuantity).sum();

                            PartyDto consignor = partyService.partyResponse(lr.getConsignor());
                            tbb.setLrNumber(lr.getLrNumber());
                            tbb.setDate(lr.getDate());
                            tbb.setParty(consignor);
                            tbb.setPackages(item.getQuantity());
                            tbb.setTotalQuantity(totalQty);
                            tbb.setAmount(lr.getItemsTotalAmount());
                            tbb.setPaymentMode(lr.getPaymentMode());
                            return tbb;
                        })
                )
                .toList();

        return flatList.stream()
                .collect(Collectors.groupingBy(TbbReport::getLrNumber))
                .entrySet()
                .stream()
                .map(entry -> {
                    String lrNumber = entry.getKey();
                    List<TbbReport> rows = entry.getValue();

                    TbbReport first = rows.get(0); // same LR -> same data

                    int totalQty = rows.stream().mapToInt(TbbReport::getPackages).sum();
                    int totalQty2 = rows.stream().mapToInt(TbbReport::getTotalQuantity).sum();

                    TbbReport finalReport = new TbbReport();
                    finalReport.setLrNumber(lrNumber);
                    finalReport.setDate(first.getDate());
                    finalReport.setParty(first.getParty());
                    finalReport.setPackages(totalQty);
                    finalReport.setTotalQuantity(totalQty2);
                    finalReport.setAmount(first.getAmount());
                    finalReport.setPaymentMode(first.getPaymentMode());

                    return finalReport;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<BothTbbReport> getBothTbbReportByStartAndEndDate(String startDate, String endDate) {
        List<LrInformation> all = lrInformationRepository.findAll();
        List<BothTbbReport> flatList = all.stream()
                .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                        lr.getDate().compareTo(endDate) <= 0)
                .filter(lr -> "TBB".equalsIgnoreCase(lr.getPaymentMode()))
                .flatMap(lr -> lr.getLrItems().stream()
                        .map(item -> {
                            BothTbbReport tbb = new BothTbbReport();
                            int totalQty = lr.getLrItems().stream().mapToInt(LrItems::getQuantity).sum();

                            PartyDto consignor = partyService.partyResponse(lr.getConsignor());
                            PartyDto consignee = partyService.partyResponse(lr.getConsignee());
                            tbb.setLrNumber(lr.getLrNumber());
                            tbb.setDate(lr.getDate());
                            tbb.setConsignee(consignee);
                            tbb.setConsignor(consignor);
                            tbb.setPackages(item.getQuantity());
                            tbb.setTotalItemQty(totalQty);
                            tbb.setCrossingAmount(lr.getCrossFreight());
                            tbb.setFreight(lr.getItemsTotalAmount());
                            tbb.setPaymentMode(lr.getPaymentMode());
                            return tbb;
                        })
                )
                .toList();

        return flatList.stream()
                .collect(Collectors.groupingBy(BothTbbReport::getLrNumber))
                .entrySet()
                .stream()
                .map(entry -> {

                    String lrNumber = entry.getKey();
                    List<BothTbbReport> rows = entry.getValue();

                    BothTbbReport first = rows.get(0); // same LR -> same data

                    int totalQty = rows.stream().mapToInt(BothTbbReport::getPackages).sum();
                    int totalQty2 = rows.stream().mapToInt(BothTbbReport::getTotalItemQty).sum();

                    BothTbbReport finalReport = new BothTbbReport();
                    finalReport.setLrNumber(lrNumber);
                    finalReport.setDate(first.getDate());
                    finalReport.setConsignee(first.getConsignee());
                    finalReport.setConsignor(first.getConsignor());
                    finalReport.setPackages(totalQty);
                    finalReport.setTotalItemQty(totalQty2);
                    finalReport.setCrossingAmount(first.getCrossingAmount());
                    finalReport.setFreight(first.getFreight());
                    finalReport.setPaymentMode(first.getPaymentMode());

                    return finalReport;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<BothTbbReport> getBookingReportByStartAndEndDate(String paymentMode, String startDate, String endDate) {
        List<LrInformation> all = lrInformationRepository.findAll();
        List<BothTbbReport> flatList;
        if(!Objects.equals(paymentMode, "ALL")){
            flatList = all.stream()
                    .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                            lr.getDate().compareTo(endDate) <= 0 && lr.getPaymentMode().equals(paymentMode))
                    .flatMap(lr -> lr.getLrItems().stream()
                            .map(item -> {
                                BothTbbReport tbb = new BothTbbReport();
                                PartyDto consignor = partyService.partyResponse(lr.getConsignor());
                                PartyDto consignee = partyService.partyResponse(lr.getConsignee());
                                tbb.setLrNumber(lr.getLrNumber());
                                tbb.setDate(lr.getDate());
                                tbb.setConsignee(consignee);
                                tbb.setConsignor(consignor);
                                tbb.setPackages(item.getQuantity());
                                tbb.setCrossingAmount(lr.getCrossFreight());
                                tbb.setFreight(lr.getItemsTotalAmount());
                                tbb.setPaymentMode(lr.getPaymentMode());
                                return tbb;
                            })
                    )
                    .toList();
        } else {
            flatList = all.stream()
                    .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                            lr.getDate().compareTo(endDate) <= 0)
                    .flatMap(lr -> lr.getLrItems().stream()
                            .map(item -> {
                                BothTbbReport tbb = new BothTbbReport();
                                PartyDto consignor = partyService.partyResponse(lr.getConsignor());
                                PartyDto consignee = partyService.partyResponse(lr.getConsignee());
                                tbb.setLrNumber(lr.getLrNumber());
                                tbb.setDate(lr.getDate());
                                tbb.setConsignee(consignee);
                                tbb.setConsignor(consignor);
                                tbb.setPackages(item.getQuantity());
                                tbb.setCrossingAmount(lr.getCrossFreight());
                                tbb.setFreight(lr.getItemsTotalAmount());
                                tbb.setPaymentMode(lr.getPaymentMode());
                                return tbb;
                            })
                    )
                    .toList();
        }

        return flatList.stream()
                .collect(Collectors.groupingBy(BothTbbReport::getLrNumber))
                .entrySet()
                .stream()
                .map(entry -> {

                    String lrNumber = entry.getKey();
                    List<BothTbbReport> rows = entry.getValue();

                    BothTbbReport first = rows.get(0); // same LR -> same data

                    int totalQty = rows.stream().mapToInt(BothTbbReport::getPackages).sum();

                    BothTbbReport finalReport = new BothTbbReport();
                    finalReport.setLrNumber(lrNumber);
                    finalReport.setDate(first.getDate());
                    finalReport.setConsignee(first.getConsignee());
                    finalReport.setConsignor(first.getConsignor());
                    finalReport.setPackages(totalQty);
                    finalReport.setCrossingAmount(first.getCrossingAmount());
                    finalReport.setFreight(first.getFreight());
                    finalReport.setPaymentMode(first.getPaymentMode());

                    return finalReport;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<BothTbbReport> getBookingReportByConsigneeStartAndEndDate(UUID consigneeId, String startDate, String endDate, String paymentMode) {
        List<LrInformation> all = lrInformationRepository.findAll();
        List<BothTbbReport> flatList;
        if(!Objects.equals(paymentMode, "ALL")){
            flatList = all.stream()
                    .filter(lr -> lr.getConsignee().getId().equals(consigneeId))
                    .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                            lr.getDate().compareTo(endDate) <= 0 && lr.getPaymentMode().equals(paymentMode))
                    .flatMap(lr -> lr.getLrItems().stream()
                            .map(item -> {
                                BothTbbReport tbb = new BothTbbReport();
                                PartyDto consignor = partyService.partyResponse(lr.getConsignor());
                                PartyDto consignee = partyService.partyResponse(lr.getConsignee());
                                tbb.setLrNumber(lr.getLrNumber());
                                tbb.setDate(lr.getDate());
                                tbb.setConsignee(consignee);
                                tbb.setConsignor(consignor);
                                tbb.setPackages(item.getQuantity());
                                tbb.setCrossingAmount(lr.getCrossFreight());
                                tbb.setFreight(lr.getItemsTotalAmount());
                                tbb.setPaymentMode(lr.getPaymentMode());
                                return tbb;
                            })
                    )
                    .toList();
        } else {
            flatList = all.stream()
                    .filter(lr -> lr.getConsignee().getId().equals(consigneeId))
                    .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                            lr.getDate().compareTo(endDate) <= 0)
                    .flatMap(lr -> lr.getLrItems().stream()
                            .map(item -> {
                                BothTbbReport tbb = new BothTbbReport();
                                PartyDto consignor = partyService.partyResponse(lr.getConsignor());
                                PartyDto consignee = partyService.partyResponse(lr.getConsignee());
                                tbb.setLrNumber(lr.getLrNumber());
                                tbb.setDate(lr.getDate());
                                tbb.setConsignee(consignee);
                                tbb.setConsignor(consignor);
                                tbb.setPackages(item.getQuantity());
                                tbb.setCrossingAmount(lr.getCrossFreight());
                                tbb.setFreight(lr.getItemsTotalAmount());
                                tbb.setPaymentMode(lr.getPaymentMode());
                                return tbb;
                            })
                    )
                    .toList();
        }

        return flatList.stream()
                .collect(Collectors.groupingBy(BothTbbReport::getLrNumber))
                .entrySet()
                .stream()
                .map(entry -> {

                    String lrNumber = entry.getKey();
                    List<BothTbbReport> rows = entry.getValue();

                    BothTbbReport first = rows.get(0); // same LR -> same data

                    int totalQty = rows.stream().mapToInt(BothTbbReport::getPackages).sum();

                    BothTbbReport finalReport = new BothTbbReport();
                    finalReport.setLrNumber(lrNumber);
                    finalReport.setDate(first.getDate());
                    finalReport.setConsignee(first.getConsignee());
                    finalReport.setConsignor(first.getConsignor());
                    finalReport.setPackages(totalQty);
                    finalReport.setCrossingAmount(first.getCrossingAmount());
                    finalReport.setFreight(first.getFreight());
                    finalReport.setPaymentMode(first.getPaymentMode());

                    return finalReport;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<BothTbbReport> getBookingReportByConsignorStartAndEndDate(UUID consignorId, String startDate, String endDate, String paymentMode) {
        List<LrInformation> all = lrInformationRepository.findAll();
        List<BothTbbReport> flatList;
        if(!Objects.equals(paymentMode, "ALL")){
            flatList = all.stream()
                    .filter(lr -> lr.getConsignor().getId().equals(consignorId))
                    .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                            lr.getDate().compareTo(endDate) <= 0 && lr.getPaymentMode().equals(paymentMode))
                    .flatMap(lr -> lr.getLrItems().stream()
                            .map(item -> {
                                BothTbbReport tbb = new BothTbbReport();
                                PartyDto consignor = partyService.partyResponse(lr.getConsignor());
                                PartyDto consignee = partyService.partyResponse(lr.getConsignee());
                                tbb.setLrNumber(lr.getLrNumber());
                                tbb.setDate(lr.getDate());
                                tbb.setConsignee(consignee);
                                tbb.setConsignor(consignor);
                                tbb.setPackages(item.getQuantity());
                                tbb.setCrossingAmount(lr.getCrossFreight());
                                tbb.setFreight(lr.getItemsTotalAmount());
                                tbb.setPaymentMode(lr.getPaymentMode());
                                return tbb;
                            })
                    )
                    .toList();
        } else {
            flatList = all.stream()
                    .filter(lr -> lr.getConsignor().getId().equals(consignorId))
                    .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                            lr.getDate().compareTo(endDate) <= 0)
                    .flatMap(lr -> lr.getLrItems().stream()
                            .map(item -> {
                                BothTbbReport tbb = new BothTbbReport();
                                PartyDto consignor = partyService.partyResponse(lr.getConsignor());
                                PartyDto consignee = partyService.partyResponse(lr.getConsignee());
                                tbb.setLrNumber(lr.getLrNumber());
                                tbb.setDate(lr.getDate());
                                tbb.setConsignee(consignee);
                                tbb.setConsignor(consignor);
                                tbb.setPackages(item.getQuantity());
                                tbb.setCrossingAmount(lr.getCrossFreight());
                                tbb.setFreight(lr.getItemsTotalAmount());
                                tbb.setPaymentMode(lr.getPaymentMode());
                                return tbb;
                            })
                    )
                    .toList();
        }

        return flatList.stream()
                .collect(Collectors.groupingBy(BothTbbReport::getLrNumber))
                .entrySet()
                .stream()
                .map(entry -> {

                    String lrNumber = entry.getKey();
                    List<BothTbbReport> rows = entry.getValue();

                    BothTbbReport first = rows.get(0); // same LR -> same data

                    int totalQty = rows.stream().mapToInt(BothTbbReport::getPackages).sum();

                    BothTbbReport finalReport = new BothTbbReport();
                    finalReport.setLrNumber(lrNumber);
                    finalReport.setDate(first.getDate());
                    finalReport.setConsignee(first.getConsignee());
                    finalReport.setConsignor(first.getConsignor());
                    finalReport.setPackages(totalQty);
                    finalReport.setCrossingAmount(first.getCrossingAmount());
                    finalReport.setFreight(first.getFreight());
                    finalReport.setPaymentMode(first.getPaymentMode());

                    return finalReport;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<LrResponse> getStockReportByDates(String startDate, String endDate) {
        return lrInformationRepository.findAll().stream()
                .filter(lr -> lr.getDate().compareTo(startDate) >= 0 &&
                        lr.getDate().compareTo(endDate) <= 0)
                .filter(lr -> Boolean.FALSE.equals(lr.getIsLrAddedToMemo()))
                .map(this::getLrResponse)
                .toList();
    }

}

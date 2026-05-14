package com.patilroadwaysbackend.services.impl;

import com.patilroadwaysbackend.modals.Party;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.PartyDto;
import com.patilroadwaysbackend.repositories.LrInformationRepository;
import com.patilroadwaysbackend.repositories.PartyRepository;
import com.patilroadwaysbackend.services.PartyService;
import jakarta.persistence.criteria.Predicate;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@AllArgsConstructor
public class PartyServiceImpl implements PartyService {

    private final PartyRepository partyRepository;
    private final LrInformationRepository lrInformationRepository;
    private final PaginationResponseImpl paginationResponse;

    @Override
    public Party createParty(PartyDto partyDto) {
        Party party = new Party();
        party.setName(partyDto.getName());
        party.setContact(partyDto.getContact());
        party.setAddress(partyDto.getAddress());
        party.setPartType(partyDto.getPartType());
        party.setPartyCode(generatePartyCode());
        return partyRepository.save(party);
    }

    /**
     * Generate unique party code based on current date and time
     * @return
     */
    public static String generatePartyCode() {
        SimpleDateFormat sdf = new SimpleDateFormat("ddMMyy-HHmmss");
        return sdf.format(new Date());
    }

    @Override
    public PartyDto getPartyById(UUID partyId) {
        return partyResponse(partyRepository.findById(partyId).orElseThrow(() -> new RuntimeException("Party not found")));
    }

    /**
     * Convert Party entity to PartyDto
     * @param party
     * @return
     */
    public PartyDto partyResponse(Party party){
        PartyDto party1 = new PartyDto();
        party1.setId(party.getId());
        party1.setName(party.getName());
        party1.setContact(party.getContact());
        party1.setAddress(party.getAddress());
        party1.setPartType(party.getPartType());
        party1.setPartyCode(party.getPartyCode());
        return party1;
    }

    @Override
    public Party updateParty(PartyDto partyDto) {
        Optional<Party> optionalParty = partyRepository.findById(partyDto.getId());
        if (optionalParty.isPresent()){
            Party existingParty = optionalParty.get();
            existingParty.setName(partyDto.getName());
            existingParty.setContact(partyDto.getContact());
            existingParty.setAddress(partyDto.getAddress());
            existingParty.setPartType(partyDto.getPartType());
            return partyRepository.save(existingParty);
        }else {
            throw new RuntimeException("Party not found");
        }
    }

    @Override
    public boolean deleteParty(UUID partyId) {
        Optional<Party> optionalParty = partyRepository.findById(partyId);
        if (optionalParty.isPresent()){
            partyRepository.delete(optionalParty.get());
            return true;
        }
        return false;
    }

    @Override
    public PartyDto getPartyByName(String partyName) {
        return null;
    }

    @Override
    public PartyDto getPartyByContact(String contact) {
        return null;
    }

    @Override
    public PaginatedResponse<PartyDto> getAllParties(int pageNo, int size) {
        Page<Party> parties = partyRepository.findAll(PageRequest.of(pageNo, size));
        if (!parties.getContent().isEmpty()){
            List<PartyDto> partyDtos = parties.getContent().stream().map(this::partyResponse).toList();
            return paginationResponse.buildPaginatedResponse(partyDtos, parties);
        }
        return null;
    }

    @Override
    public List<PartyDto> search(String keyword) {
        String[] words = keyword.toLowerCase().trim().split("\\s+");
        Specification<Party> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            for (String word : words) {
                String like = "%" + word + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("address")), like),
                        cb.like(cb.lower(root.get("partyCode")), like),
                        cb.like(cb.lower(root.get("contact")), like)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return partyRepository.findAll(spec)
                .stream()
                .map(this::partyResponse)
                .toList();
    }


    @Override
    public List<PartyDto> searchConsignee(String keyword) {
        String[] words = keyword.toLowerCase().trim().split("\\s+");
        Specification<Party> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(
                    cb.equal(root.get("partType"), "माल घेणार")
            );
            for (String word : words) {
                String like = "%" + word + "%";
                predicates.add(
                        cb.or(
                                cb.like(cb.lower(root.get("name")), like),
                                cb.like(cb.lower(root.get("address")), like),
                                cb.like(cb.lower(root.get("partyCode")), like),
                                cb.like(cb.lower(root.get("contact")), like)
                        )
                );
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return partyRepository.findAll(spec)
                .stream()
                .map(this::partyResponse)
                .toList();
    }


    @Override
    public List<PartyDto> searchConsignor(String keyword) {
        String[] words = keyword.toLowerCase().trim().split("\\s+");
        Specification<Party> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(
                    cb.equal(root.get("partType"), "माल पाठवणार")
            );
            for (String word : words) {
                if (word.length() < 2) continue; // optional but recommended
                String like = "%" + word + "%";
                predicates.add(
                        cb.or(
                                cb.like(cb.lower(root.get("name")), like),
                                cb.like(cb.lower(root.get("address")), like),
                                cb.like(cb.lower(root.get("partyCode")), like),
                                cb.like(cb.lower(root.get("contact")), like)
                        )
                );
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return partyRepository.findAll(spec)
                .stream()
                .map(this::partyResponse)
                .toList();
    }


    @Override
    public List<PartyDto> getPartyByType(String partyType) {
        return partyRepository.findByPartType(partyType).stream().map(this::partyResponse).toList();
    }

    @Override
    public List<PartyDto> getInactivePartiesForLastMonth() {
        String cutoffDate = LocalDate.now().minusMonths(1).toString();
        Set<UUID> activePartyIds = lrInformationRepository.findAll().stream()
                .filter(lr -> lr.getDate().compareTo(cutoffDate) >= 0)
                .flatMap(lr -> Stream.of(
                        lr.getConsignor() != null ? lr.getConsignor().getId() : null,
                        lr.getConsignee() != null ? lr.getConsignee().getId() : null
                ))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<Party> allParties = partyRepository.findAll();
        List<PartyDto> collect = allParties.stream().map(this::partyResponse).toList();

        return collect.stream()
                .filter(p -> !activePartyIds.contains(p.getId()))
                .collect(Collectors.toList());
    }

}

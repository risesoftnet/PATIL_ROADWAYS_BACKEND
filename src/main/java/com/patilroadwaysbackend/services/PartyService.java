package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.Party;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.PartyDto;

import java.util.List;
import java.util.UUID;

public interface PartyService {

    Party createParty(PartyDto partyDto);

    PartyDto getPartyById(UUID partyId);

    Party updateParty(PartyDto partyDto);

    boolean deleteParty(UUID partyId);

    PartyDto getPartyByName(String partyName);

    PartyDto getPartyByContact(String contact);

    PaginatedResponse<PartyDto> getAllParties(int pageNo, int size);

    List<PartyDto> search(String keyword);

    List<PartyDto> searchConsignee(String keyword);

    List<PartyDto> searchConsignor(String keyword);

    List<PartyDto> getPartyByType(String partyType);

    List<PartyDto> getInactivePartiesForLastMonth();
}

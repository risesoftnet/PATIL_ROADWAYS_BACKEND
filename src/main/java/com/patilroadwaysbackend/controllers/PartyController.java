package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.Party;
import com.patilroadwaysbackend.modals.requesetDtos.PartyDto;
import com.patilroadwaysbackend.services.PartyService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/party")
@AllArgsConstructor
@CrossOrigin("*")
public class PartyController {

    private final PartyService partyService;

    @PostMapping("/create")
    public ResponseEntity<?> createParty(@RequestBody PartyDto partyDto) {
        return ResponseEntity.ok(partyService.createParty(partyDto));
    }

    @GetMapping("/get-by-id")
    public ResponseEntity<?> getPartyById(@RequestParam UUID id) {
        return ResponseEntity.ok(partyService.getPartyById(id));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateParty(@RequestBody PartyDto partyDto) {
        Party party = partyService.updateParty(partyDto);
        if(party!=null){
            return ResponseEntity.ok(true);
        } else {
            return ResponseEntity.ok(false);
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteParty(@RequestParam UUID id) {
        return ResponseEntity.ok(partyService.deleteParty(id));
    }

    @GetMapping("get-all")
    public ResponseEntity<?> getAllParties(@RequestParam(defaultValue = "0") int pageNo,
                                           @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(partyService.getAllParties(pageNo, size));
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchParties(@RequestParam String keyword) {
        return ResponseEntity.ok(partyService.search(keyword));
    }

    @GetMapping("/search-consignee")
    public ResponseEntity<?> searchConsignee(@RequestParam String keyword) {
        return ResponseEntity.ok(partyService.searchConsignee(keyword));
    }

    @GetMapping("/search-consignor")
    public ResponseEntity<?> searchConsignor(@RequestParam String keyword) {
        return ResponseEntity.ok(partyService.searchConsignor(keyword));
    }

    @GetMapping("/get-consignees")
    public ResponseEntity<?> getConsignees() {
        return ResponseEntity.ok(partyService.getPartyByType("माल घेणार"));
    }

    @GetMapping("/get-consignors")
    public ResponseEntity<?> getConsignors() {
        return ResponseEntity.ok(partyService.getPartyByType("माल पाठवणार"));
    }

}

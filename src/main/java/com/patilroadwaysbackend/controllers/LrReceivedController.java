package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.modals.LrInformation;
import com.patilroadwaysbackend.modals.reponses.LrResponse;
import com.patilroadwaysbackend.modals.requesetDtos.AppUserDto;
import com.patilroadwaysbackend.modals.requesetDtos.DriverDto;
import com.patilroadwaysbackend.modals.requesetDtos.LrReceivedDto;
import com.patilroadwaysbackend.services.LrReceivedService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/lr-received")
@AllArgsConstructor
@CrossOrigin("*")
public class LrReceivedController {

    private final LrReceivedService lrReceivedService;

    @PostMapping("/save-lr-received-data")
    public ResponseEntity<?> saveLrReceived(
            @RequestParam("receivedDate") String receivedDate,
            @RequestParam("signedLrPhoto") MultipartFile signedLrPhoto,
            @RequestParam("lrLuggagePhoto") MultipartFile lrLuggagePhoto,
            @RequestParam("lrInformationId") UUID lrInformationId,
            @RequestParam("driverId") UUID driverId){

        LrResponse lrInformation = new LrResponse();
        lrInformation.setId(lrInformationId);

        AppUserDto driverDto = new AppUserDto();
        driverDto.setId(driverId);

        LrReceivedDto lrReceivedDto = new LrReceivedDto();
        lrReceivedDto.setReceivedDate(receivedDate);
        lrReceivedDto.setSignedLrPhoto(signedLrPhoto.getOriginalFilename());
        lrReceivedDto.setLrLuggagePhoto(lrLuggagePhoto.getOriginalFilename());
        lrReceivedDto.setLrInformation(lrInformation);
        lrReceivedDto.setDriver(driverDto);

        return ResponseEntity.ok(lrReceivedService.saveLrReceivedData(lrReceivedDto,signedLrPhoto, lrLuggagePhoto));
    }

    @GetMapping("/get-all-lr-received")
    public ResponseEntity<?> getAllLrReceivedData(@RequestParam(defaultValue = "0") int pageNo,
                                                  @RequestParam(defaultValue = "10") int size){
        return ResponseEntity.ok(lrReceivedService.getAllLrReceivedData(pageNo, size));
    }

    @GetMapping("/get-lr-received-info-by-lr-number")
    public ResponseEntity<?> getLrReceivedData(@RequestParam String lrNumber){
        return ResponseEntity.ok(lrReceivedService.getLrReceivedByLrNumber(lrNumber));
    }
}

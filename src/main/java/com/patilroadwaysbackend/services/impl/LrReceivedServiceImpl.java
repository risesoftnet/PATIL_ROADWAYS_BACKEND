package com.patilroadwaysbackend.services.impl;

import com.patilroadwaysbackend.modals.AppUser;
import com.patilroadwaysbackend.modals.LrInformation;
import com.patilroadwaysbackend.modals.LrReceived;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.AppUserDto;
import com.patilroadwaysbackend.modals.requesetDtos.LrReceivedDto;
import com.patilroadwaysbackend.repositories.LrInformationRepository;
import com.patilroadwaysbackend.repositories.LrReceivedRepository;
import com.patilroadwaysbackend.services.LrReceivedService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LrReceivedServiceImpl implements LrReceivedService {

    private final LrReceivedRepository lrReceivedRepository;
    private final LrInformationRepository lrInformationRepository;
    private final PaginationResponseImpl paginationResponse;
    private final LrServiceImpl lrService;
    private final S3Client s3Client;

    @Value("${app.s3.bucket}")
    private String bucketName;

    @Override
    public LrReceivedDto saveLrReceivedData(LrReceivedDto lrReceivedDto, MultipartFile file1, MultipartFile file2) {

        String originalFilename1 = file1.getOriginalFilename();
        String originalFilename2 = file2.getOriginalFilename();
        String fileName1 = UUID.randomUUID().toString() + originalFilename1.substring(originalFilename1.lastIndexOf("."));
        String fileName2 = UUID.randomUUID().toString() + originalFilename2.substring(originalFilename2.lastIndexOf("."));

        try {
            // Upload file to S3
            PutObjectResponse putObjectResponse1 = s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fileName1)
                            .build(),
                    RequestBody.fromBytes(file1.getBytes())
            );
            PutObjectResponse putObjectResponse2 = s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fileName2)
                            .build(),
                    RequestBody.fromBytes(file2.getBytes())
            );

            // Store S3 image URL in product entity
            String imageUrl1 = "https://" + bucketName + ".s3.amazonaws.com/" + fileName1;
            String imageUrl2 = "https://" + bucketName + ".s3.amazonaws.com/" + fileName2;

            UUID lrInfoId = lrReceivedDto.getLrInformation().getId();
            LrInformation existingLr = lrInformationRepository.findById(lrInfoId)
                    .orElseThrow(() -> new RuntimeException("LR Info not found"));

            LrReceived lrReceived = lrReceivedRequest(lrReceivedDto);

            System.out.println("Driver: " + lrReceived.getDriver().getId());

            lrReceived.setLrInformation(existingLr);
            lrReceived.setSignedLrPhoto(imageUrl1);
            lrReceived.setLrLuggagePhoto(imageUrl2);
            LrReceived save = lrReceivedRepository.save(lrReceived);
            existingLr.setIsLrDelivered(true);
            lrInformationRepository.save(existingLr);
            LrReceivedDto receivedDto = new LrReceivedDto();
            receivedDto.setId(save.getId());
            receivedDto.setReceivedDate(save.getReceivedDate());
            receivedDto.setSignedLrPhoto(save.getSignedLrPhoto());
            receivedDto.setLrLuggagePhoto(save.getLrLuggagePhoto());
            return receivedDto;

        } catch (IOException e) {
            throw new RuntimeException("Error uploading file to S3", e);
        }

    }

    @Transactional
    @Override
    public PaginatedResponse<LrReceivedDto> getAllLrReceivedData(int pageNo, int size) {
        Pageable pageable = PageRequest.of(pageNo, size, Sort.by(Sort.Direction.ASC, "receivedDate"));
        Page<LrReceived> all = lrReceivedRepository.findAll(pageable);
        List<LrReceivedDto> list = all.getContent().stream().map(this::lrReceivedResponse).toList();
        return paginationResponse.buildPaginatedResponse(list, all);
    }

    @Override
    public LrReceivedDto getLrReceivedByLrNumber(String lrNumber) {
        LrReceived lrReceivedByLrInformationLrNumber = lrReceivedRepository.getLrReceivedByLrInformationLrNumber(lrNumber);
        if (lrReceivedByLrInformationLrNumber != null) {
            return lrReceivedResponse(lrReceivedByLrInformationLrNumber);
        }
        return null;
    }


    public LrReceived lrReceivedRequest(LrReceivedDto lrReceivedDto) {
        LrReceived lrReceived = new LrReceived();
        lrReceived.setId(lrReceivedDto.getId());
        lrReceived.setReceivedDate(lrReceivedDto.getReceivedDate());
        lrReceived.setSignedLrPhoto(lrReceivedDto.getSignedLrPhoto());
        lrReceived.setLrLuggagePhoto(lrReceivedDto.getLrLuggagePhoto());

        LrInformation existingLr = lrInformationRepository.findById(lrReceivedDto.getLrInformation().getId())
                .orElseThrow(() -> new RuntimeException("LR Info not found"));

        lrReceived.setLrInformation(existingLr);
        AppUserDto driver = lrReceivedDto.getDriver();
        AppUser dr = new AppUser();
        dr.setId(driver.getId());
        dr.setFullName(driver.getFullName());
        dr.setAddress(driver.getAddress());
        dr.setLicenseNumber(driver.getLicenseNumber());
        lrReceived.setDriver(dr);
        return lrReceived;
    }

    public LrReceivedDto lrReceivedResponse(LrReceived lrReceived) {
        LrReceivedDto lrReceivedDto = new LrReceivedDto();
        lrReceivedDto.setId(lrReceived.getId());
        lrReceivedDto.setReceivedDate(lrReceived.getReceivedDate());
        lrReceivedDto.setSignedLrPhoto(lrReceived.getSignedLrPhoto());
        lrReceivedDto.setLrLuggagePhoto(lrReceived.getLrLuggagePhoto());
        LrInformation lrInformation = lrReceived.getLrInformation();
        lrReceivedDto.setLrInformation(lrService.getLrResponse(lrInformation));
        AppUser driver = lrReceived.getDriver();
        AppUserDto driverDto = new AppUserDto();
        driverDto.setId(driver.getId());
        driverDto.setFullName(driver.getFullName());
        driverDto.setContact(driver.getContact());
        driverDto.setAddress(driver.getAddress());
        driverDto.setLicenseNumber(driver.getLicenseNumber());
        lrReceivedDto.setDriver(driverDto);
        return lrReceivedDto;
    }


}

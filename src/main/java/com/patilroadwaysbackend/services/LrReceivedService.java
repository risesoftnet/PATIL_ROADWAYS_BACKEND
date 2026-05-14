package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.LrReceivedDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface LrReceivedService {
    LrReceivedDto saveLrReceivedData(LrReceivedDto lrReceivedDto, MultipartFile file1, MultipartFile file2);

    PaginatedResponse<LrReceivedDto> getAllLrReceivedData(int pageNo, int size);

    LrReceivedDto getLrReceivedByLrNumber(String lrNumber);
}

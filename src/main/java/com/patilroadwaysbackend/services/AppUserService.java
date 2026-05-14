package com.patilroadwaysbackend.services;

import com.google.zxing.WriterException;
import com.patilroadwaysbackend.modals.AppUser;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.AppUserDto;
import com.patilroadwaysbackend.modals.requesetDtos.VerifyOTP;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public interface AppUserService {
    boolean getMyUserByUserName(String userName);
    AppUser getUserByUserName(String userName);

    AppUserDto createNewUser(AppUserDto myUserDto, MultipartFile file);

    boolean deleteUser(UUID id);
    AppUserDto getUserByUserId(UUID id);

    boolean existsMyUserByDepartmentId(UUID id);

    List<AppUserDto> getAllUsers();

    PaginatedResponse<AppUserDto> getAllDrivers(int pageNo, int size);

    AppUserDto updateUser(UUID id, AppUserDto myUserDto, MultipartFile file);

    int updateAllUsersWhatsapp(String whatsappApiKey, String whatsappSessionId, String whatsappQr);

    List<AppUser> search(String keyword);

    List<AppUser> searchDrivers(String keyword);

    String enableTwoFactorAuthentication(String username) throws WriterException, IOException;

    Boolean isOtpVerify(VerifyOTP verifyOTP);

    String disableTwoFactorAuthentication(String username);
}

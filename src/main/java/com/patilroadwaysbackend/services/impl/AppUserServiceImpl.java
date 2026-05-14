package com.patilroadwaysbackend.services.impl;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.patilroadwaysbackend.modals.AppUser;
import com.patilroadwaysbackend.modals.Role;
import com.patilroadwaysbackend.modals.mappers.MyUserMapper;
import com.patilroadwaysbackend.modals.reponses.PaginatedResponse;
import com.patilroadwaysbackend.modals.requesetDtos.AppUserDto;
import com.patilroadwaysbackend.modals.requesetDtos.VerifyOTP;
import com.patilroadwaysbackend.repositories.AppUserRepository;
import com.patilroadwaysbackend.services.AppUserService;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import jakarta.persistence.criteria.Join;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppUserServiceImpl implements AppUserService {

    private final AppUserRepository userRepository;
    private final PaginationResponseImpl paginationResponse;
    private final S3Client s3Client;

    @Value("${app.s3.bucket}")
    private String bucketName;

    private final GoogleAuthenticator googleAuthenticator = new GoogleAuthenticator();

    @Override
    public boolean getMyUserByUserName(String userName) {
        return userRepository.getMyUserByUsername(userName).isPresent();
    }

    @Override
    public AppUser getUserByUserName(String userName) {
        return userRepository.getMyUserByUsername(userName).get();
    }

    @Override
    public AppUserDto createNewUser(AppUserDto myUserDto, MultipartFile file) {
        if (userRepository.existsMyUserByUsername(myUserDto.getUsername())) {
            throw new RuntimeException("User with name already exists: " + myUserDto.getUsername());
        }

        if(file != null){
            String originalFilename = file.getOriginalFilename();
            String fileName = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));
            try {
                // Upload file to S3
                PutObjectResponse putObjectResponse1 = s3Client.putObject(
                        PutObjectRequest.builder()
                                .bucket(bucketName)
                                .key(fileName)
                                .build(),
                        RequestBody.fromBytes(file.getBytes())
                );

                // Store S3 image URL in product entity
                String imageUrl = "https://" + bucketName + ".s3.amazonaws.com/" + fileName;

                AppUser myUser = AppUser.builder()
                        .fullName(myUserDto.getFullName())
                        .username(myUserDto.getUsername())
                        .contact(myUserDto.getContact())
                        .password(new BCryptPasswordEncoder().encode(myUserDto.getPassword()))
                        .address(myUserDto.getAddress())
                        .salary(myUserDto.getSalary())
                        .licenseNumber(myUserDto.getLicenseNumber())
                        .isLoggedIn(false)
                        .isMultiFactor(false)
                        .imageUrl(imageUrl)
                        .role(myUserDto.getRole())
                        .whatsappApiKey(myUserDto.getWhatsappApiKey())
                        .whatsappSessionId(myUserDto.getWhatsappSessionId())
                        .whatsappQr(myUserDto.getWhatsappQr())
                        .build();
                AppUser save = userRepository.save(myUser);
                return MyUserMapper.toResponse(save);

            } catch (IOException e) {
                throw new RuntimeException("Error uploading file to S3", e);
            }
        } else {
            AppUser myUser = AppUser.builder()
                    .fullName(myUserDto.getFullName())
                    .username(myUserDto.getUsername())
                    .contact(myUserDto.getContact())
                    .password(new BCryptPasswordEncoder().encode(myUserDto.getPassword()))
                    .address(myUserDto.getAddress())
                    .salary(myUserDto.getSalary())
                    .licenseNumber(myUserDto.getLicenseNumber())
                    .isLoggedIn(false)
                    .isMultiFactor(false)
                    .imageUrl(null)
                    .role(myUserDto.getRole())
                    .whatsappApiKey(myUserDto.getWhatsappApiKey())
                    .whatsappSessionId(myUserDto.getWhatsappSessionId())
                    .whatsappQr(myUserDto.getWhatsappQr())
                    .build();
            AppUser save = userRepository.save(myUser);
            return MyUserMapper.toResponse(save);
        }
    }

    @Override
    public boolean deleteUser(UUID id) {
        AppUser myUser = userRepository.getMyUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        if (myUser != null) {
            userRepository.delete(myUser);
            return true;
        }
        return false;
    }

    @Override
    public AppUserDto getUserByUserId(UUID id) {
        AppUser myUser = userRepository.getMyUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return MyUserMapper.toResponse(myUser);
    }

    @Override
    public AppUserDto updateUser(UUID id, AppUserDto myUserDto, MultipartFile file) {
        AppUser myUser = userRepository.getMyUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));


        try {
            if (file != null) {
                String originalFilename = file.getOriginalFilename();
                String fileName = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));
                PutObjectResponse putObjectResponse1 = s3Client.putObject(
                        PutObjectRequest.builder()
                                .bucket(bucketName)
                                .key(fileName)
                                .build(),
                        RequestBody.fromBytes(file.getBytes())
                );

                String imageUrl = "https://" + bucketName + ".s3.amazonaws.com/" + fileName;
                myUser.setImageUrl(imageUrl);
            }

            myUser.setFullName(myUserDto.getFullName() != null ? myUserDto.getFullName() : myUser.getFullName());

            myUser.setLicenseNumber(myUserDto.getLicenseNumber() != null ? myUserDto.getLicenseNumber() : myUser.getLicenseNumber());

            myUser.setSalary(myUserDto.getSalary() != null ? myUserDto.getSalary() : myUser.getSalary());

            if (myUserDto.getUsername() != null && !myUserDto.getUsername().isBlank()) {
                myUser.setUsername(myUserDto.getUsername());
            }
            if (myUserDto.getContact() != null && !myUserDto.getContact().isBlank()) {
                myUser.setContact(myUserDto.getContact());
            }
            if (myUserDto.getPassword() != null && !myUserDto.getPassword().isBlank()) {
                myUser.setPassword(new BCryptPasswordEncoder().encode(myUserDto.getPassword()));
            }
            if (myUserDto.getAddress() != null && !myUserDto.getAddress().isBlank()) {
                myUser.setAddress(myUserDto.getAddress());
            }
            if (myUserDto.getRole() != null) {
                myUser.setRole(myUserDto.getRole());
            }

            if (myUserDto.getWhatsappApiKey() != null) {
                myUser.setWhatsappApiKey(myUserDto.getWhatsappApiKey());
            }
            if (myUserDto.getWhatsappSessionId() != null) {
                myUser.setWhatsappSessionId(myUserDto.getWhatsappSessionId());
            }
            if (myUserDto.getWhatsappQr() != null) {
                myUser.setWhatsappQr(myUserDto.getWhatsappQr());
            }
            AppUser updatedUser = userRepository.save(myUser);
            return MyUserMapper.toResponse(updatedUser);

        } catch (IOException e) {
            throw new RuntimeException("Error uploading file to S3", e);
        }
    }

    @Override
    public int updateAllUsersWhatsapp(String whatsappApiKey, String whatsappSessionId, String whatsappQr) {
        return userRepository.updateWhatsappDetailsForAllUsers(whatsappApiKey, whatsappSessionId, whatsappQr);
    }

    @Override
    public boolean existsMyUserByDepartmentId(UUID id) {
        return false;
    }

    @Override
    public List<AppUserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() != null && !user.getRole().getRoleName().equalsIgnoreCase("SUPER_ADMIN") && !user.getRole().getRoleName().equalsIgnoreCase("DRIVER"))
                .map(MyUserMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PaginatedResponse<AppUserDto> getAllDrivers(int pageNo, int size) {
        Pageable pageable = PageRequest.of(pageNo, size);
        Page<AppUser> all = userRepository.findAll(pageable);
        List<AppUserDto> driver = all
                .stream()
                .filter(user -> user.getRole() != null && user.getRole().getRoleName().equalsIgnoreCase("DRIVER"))
                .map(MyUserMapper::toResponse)
                .collect(Collectors.toList());
        return paginationResponse.buildPaginatedResponse(driver, all);
    }

    @Override
    public List<AppUser> search(String keyword) {
        Specification<AppUser> specification = (root, query, criteriaBuilder) -> {
            String likePattern = "%" + keyword.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("username")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("address")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("licenseNumber")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("contact")), likePattern)

            );
        };
        return userRepository.findAll(specification);
    }

    @Override
    public List<AppUser> searchDrivers(String keyword) {
        Specification<AppUser> specification = (root, query, criteriaBuilder) -> {
            // Like pattern for searching
            String likePattern = "%" + keyword.toLowerCase() + "%";

            // Join with the Role entity to filter users with the role 'DRIVER'
            Join<AppUser, Role> roleJoin = root.join("role");

            return criteriaBuilder.and(
                    // Match the 'DRIVER' role
                    criteriaBuilder.equal(roleJoin.get("roleName"), "DRIVER"),
                    // Add the search conditions on fullName, username, address, etc.
                    criteriaBuilder.or(
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), likePattern),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("username")), likePattern),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("address")), likePattern),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("licenseNumber")), likePattern),
                            criteriaBuilder.like(criteriaBuilder.lower(root.get("contact")), likePattern)
                    )
            );
        };

        return userRepository.findAll(specification);

    }

    @Override
    public String enableTwoFactorAuthentication(String username) throws WriterException, IOException {
        Optional<AppUser> user = userRepository.getMyUserByUsername(username);
        if (user.isEmpty()) {
            return "User Not Found";
        }

        if (user.get().getSecretKey() != null) {
            return "User Already Enabled Authentication";
        }

        String generatedKey = generateKey();  // generate secret key

        String qrCodeUrl = "otpauth://totp/KingRoad:" + user.get().getUsername() +
                "?secret=" + generatedKey + "&issuer=KingRoad"; // generate QR code URL

        // Generate QR code image
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(qrCodeUrl, BarcodeFormat.QR_CODE, 300, 300);
        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
        String s = Base64.getEncoder().encodeToString(pngOutputStream.toByteArray());


        // Save secret key and QR code to user
        // You might want to prefix the string with "data:image/png;base64," when using it in an <img> tag

        user.get().setSecretKey(generatedKey);
        user.get().setQrImageCode(s);
        user.get().setIsMultiFactor(true);
        userRepository.save(user.get());
        return s;
    }


    @Override
    public Boolean isOtpVerify(VerifyOTP verifyOTP) {
        Optional<AppUser> user = userRepository.getMyUserByUsername(verifyOTP.getUsername());
        String secreteKey = user.get().getSecretKey();
        return googleAuthenticator.authorize(secreteKey, verifyOTP.getOtp());
    }

    /**
     * Generate a secret key for Google Authenticator
     *
     * @return
     */
    private String generateKey() {
        GoogleAuthenticatorKey key = googleAuthenticator.createCredentials();
        return key.getKey();
    }

    @Override
    public String disableTwoFactorAuthentication(String username) {
        Optional<AppUser> user = userRepository.getMyUserByUsername(username);
        if (user.isPresent()) {
            user.get().setSecretKey(null);
            user.get().setIsMultiFactor(false);
            user.get().setQrImageCode(null);
            userRepository.save(user.get());
            return "Two Factor Authentication Disabled";
        } else {
            return "User Not Found";
        }
    }


}

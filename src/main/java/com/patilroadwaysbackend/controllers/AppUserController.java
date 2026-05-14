package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.customExceptions.ResourceNotFoundException;
import com.patilroadwaysbackend.modals.AppUser;
import com.patilroadwaysbackend.modals.reponses.ApiResponse;
import com.patilroadwaysbackend.modals.requesetDtos.AppUserDto;
import com.patilroadwaysbackend.modals.requesetDtos.RoleDto;
import com.patilroadwaysbackend.modals.requesetDtos.VerifyOTP;
import com.patilroadwaysbackend.services.AppUserService;
import com.patilroadwaysbackend.services.RoleService;
//import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
@AllArgsConstructor
@CrossOrigin("*")
public class AppUserController {

    private final AppUserService appUserService;
    private final RoleService roleService;

    @PostMapping(value = "/create-user", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AppUserDto> createUser(@RequestPart("obj") AppUserDto myUserDto,
            @RequestPart(value = "file", required = false) MultipartFile file){
        AppUserDto newUser = appUserService.createNewUser(myUserDto, file);
        return ResponseEntity.ok(newUser);
    }

    @PutMapping(value = "/update-user/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AppUserDto> updateUser(
            @PathVariable UUID id,
            @RequestPart("obj") AppUserDto myUserDto,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        AppUserDto userDto = appUserService.updateUser(id, myUserDto, file);
        return ResponseEntity.ok(userDto);
    }


    @DeleteMapping("/delete-user/{id}")
    public ResponseEntity<?> deleteUser(
            @PathVariable UUID id) {
        return ResponseEntity.ok(appUserService.deleteUser(id));
    }

    @GetMapping("/get-user/{id}")
    public ResponseEntity<?> getUser(
            @PathVariable UUID id) {
        return ResponseEntity.ok(appUserService.getUserByUserId(id));
    }

    @GetMapping("/get-all-users")
    public ResponseEntity<List<AppUserDto>> createAdmin(){
        List<AppUserDto> newUser = appUserService.getAllUsers();
        return ResponseEntity.ok(newUser);
    }


    @GetMapping("/get-all-roles")
    public ResponseEntity<?> getAllRoles(){
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @PostMapping("/create-role")
    public ResponseEntity<?> createRole(@RequestBody RoleDto role){
        return ResponseEntity.ok(roleService.createRole(role));
    }

    @GetMapping("/get-role-by-role-name")
    public ResponseEntity<?> getRoleByRoleName(@RequestParam String roleName)  {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(roleService.getRoleByRoleName(roleName));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.OK).body(null);
        }
    }

    @PutMapping("/update-role")
    public ResponseEntity<?> updateRole(@RequestBody RoleDto roleDto) throws ResourceNotFoundException {
        return ResponseEntity.status(HttpStatus.OK).body(roleService.updateRole(roleDto));
    }


    @DeleteMapping("/delete-role")
    public ResponseEntity<?> deleteRole(@RequestParam UUID roleId){
        ApiResponse<?> response = roleService.deleteRole(roleId);
        if(response.isSuccess()){
            return ResponseEntity.status(HttpStatus.OK).body(response);
        }else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchUser(@RequestParam String keyword){
        return ResponseEntity.ok(appUserService.search(keyword));
    }

    @PostMapping("/enable-two-factor")
    public ResponseEntity<?> enableTwoFactorAuthentication(@RequestParam String username) {
        try {
            String qrCodeUrl = appUserService.enableTwoFactorAuthentication(username);
            return ResponseEntity.ok(qrCodeUrl);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error enabling two-factor authentication: " + e.getMessage());
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOTP verifyOTP) {
        try {
            Boolean isVerified = appUserService.isOtpVerify(verifyOTP);
            return ResponseEntity.ok(isVerified);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error verifying OTP: " + e.getMessage());
        }
    }

    @PostMapping("/disable-two-factor")
    public ResponseEntity<?> disableTwoFactorAuthentication(@RequestParam String username) {
        try {
            String result = appUserService.disableTwoFactorAuthentication(username);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error disabling two-factor authentication: " + e.getMessage());
        }
    }

    @GetMapping("/get-user-by-username")
    public ResponseEntity<?> getUserByUserName(@RequestParam String userName) {
        try {
            AppUser user = appUserService.getUserByUserName(userName);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found: " + e.getMessage());
        }
    }

    @GetMapping("/search-drivers")
    public ResponseEntity<?> searchDrivers(@RequestParam String keyword) {
        return ResponseEntity.ok(appUserService.searchDrivers(keyword));
    }

}

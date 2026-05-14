package com.patilroadwaysbackend.modals.mappers;

import com.patilroadwaysbackend.modals.AppUser;
import com.patilroadwaysbackend.modals.requesetDtos.AppUserDto;

public class MyUserMapper {
    public static AppUserDto toResponse(AppUser user){
        if(user == null){
            return null;
        }
        AppUserDto myUserDto = new AppUserDto();
        myUserDto.setId(user.getId());
        myUserDto.setFullName(user.getFullName());
        myUserDto.setUsername(user.getUsername());
        myUserDto.setContact(user.getContact());
        myUserDto.setPassword(user.getPassword());
        myUserDto.setAddress(user.getAddress());
        myUserDto.setSalary(user.getSalary());
        myUserDto.setImageUrl(user.getImageUrl());
        myUserDto.setLicenseNumber(user.getLicenseNumber());
        myUserDto.setIsMultiFactor(user.getIsMultiFactor());
        myUserDto.setIsLoggedIn(user.getIsLoggedIn());
        myUserDto.setCreatedAt(user.getCreatedAt());
        myUserDto.setUpdatedAt(user.getUpdatedAt());
        myUserDto.setRole(user.getRole());

        return myUserDto;
    }

}

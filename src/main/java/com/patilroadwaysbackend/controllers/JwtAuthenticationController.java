package com.patilroadwaysbackend.controllers;

import com.patilroadwaysbackend.configurations.jwt.JwtUtils;
import com.patilroadwaysbackend.customExceptions.UserAlreadyPresentException;
import com.patilroadwaysbackend.modals.AppUser;
import com.patilroadwaysbackend.modals.Permissions;
import com.patilroadwaysbackend.modals.Privilege;
import com.patilroadwaysbackend.modals.Role;
import com.patilroadwaysbackend.modals.reponses.JwtResponse;
import com.patilroadwaysbackend.modals.requesetDtos.JwtRequest;
import com.patilroadwaysbackend.modals.requesetDtos.PermissionDto;
import com.patilroadwaysbackend.modals.requesetDtos.RoleDto;
import com.patilroadwaysbackend.repositories.AppUserRepository;
import com.patilroadwaysbackend.repositories.PermissionRepository;
import com.patilroadwaysbackend.repositories.RoleRepository;
import com.patilroadwaysbackend.services.RoleService;
import com.patilroadwaysbackend.services.jwt.AppUserDetailsService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/service")
@CrossOrigin("*")
public class JwtAuthenticationController {

    private final AppUserDetailsService userDetailsService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RoleService roleService;

    @PostConstruct
    public void createAdmin() throws UserAlreadyPresentException, IOException {
        Optional<AppUser> optionalUser = userRepository.getMyUserByUsername("patil@road.com");
        if (optionalUser.isEmpty()) {
            Role savedRole = roleRepository.findByRoleName("SUPER_ADMIN")
                    .orElseGet(() -> {
                        Role role = new Role();
                        role.setRoleName("SUPER_ADMIN");
                        role.setRoleDescription("This is super admin role");
                        return roleRepository.save(role);
                    });

            if (permissionRepository.getPermissionsByRole(savedRole).isEmpty()) {
                Privilege privilege = new Privilege();
                privilege.setWritePermission("WRITE");
                privilege.setReadPermission("READ");
                privilege.setDeletePermission("DELETE");
                privilege.setUpdatePermission("UPDATE");

                Permissions permissions = new Permissions();
                permissions.setUserPermission("ALL_PERMISSIONS");
                permissions.setRole(savedRole);
                permissions.setPrivilege(privilege);
                roleService.createPermissions(List.of(permissions));
            }

            AppUser user = new AppUser();
            user.setFullName("Head Office");
            user.setUsername("patil@road.com");
            user.setAddress("Super admin address");
            user.setContact("-");
            user.setRole(savedRole);
            user.setPassword(new BCryptPasswordEncoder().encode("1234"));
            userRepository.save(user);
        }
    }

    @PostMapping("/login")
    public JwtResponse createAuthenticationToken(@RequestBody JwtRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Incorrect Username or Password.");
        }
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        Optional<AppUser> optionalUser = userRepository.getMyUserByUsername(userDetails.getUsername());
        final String jwt = jwtUtils.generateToken(userDetails.getUsername());
        AppUser appUser = optionalUser.get();
        appUser.setIsLoggedIn(true);
        userRepository.save(appUser);
        JwtResponse response = new JwtResponse();
        if (optionalUser.isPresent()) {
            response.setJwtToken(jwt);
            Role role = optionalUser.get().getRole();

            RoleDto roleDto = new RoleDto();

            roleDto.setRoleId(role.getId());
            roleDto.setRoleName(role.getRoleName());
            roleDto.setRoleDescription(role.getRoleDescription());

            List<PermissionDto> permissionDtos = new ArrayList<>();
            for (Permissions permission : role.getPermissions()) {
                PermissionDto permissionDto = new PermissionDto();
                List<String> privileges = new ArrayList<>();
                permissionDto.setUserPermission(permission.getUserPermission());
                privileges.add(permission.getPrivilege().getReadPermission());
                privileges.add(permission.getPrivilege().getWritePermission());
                privileges.add(permission.getPrivilege().getUpdatePermission());
                privileges.add(permission.getPrivilege().getDeletePermission());

                permissionDto.setPrivileges(privileges);
                permissionDtos.add(permissionDto);
            }

            roleDto.setPermissions(permissionDtos);

            response.setRole(roleDto);
            AppUser user = optionalUser.get();
            response.setUserId(user.getId());
            response.setIsLoggedIn(user.getIsLoggedIn());
            response.setIsMultiFactor(user.getIsMultiFactor());
            response.setFullName(user.getFullName());
            response.setUsername(user.getUsername());
            response.setImageUrl(user.getImageUrl());
            response.setUpdatedAt(user.getUpdatedAt());

            response.setWhatsappApiKey(user.getWhatsappApiKey());
            response.setWhatsappSessionId(user.getWhatsappSessionId());
            response.setWhatsappQr(user.getWhatsappQr());
            return response;
        }
        return null;
    }

    @PostMapping("/is-token-expired")
    public ResponseEntity<?> idTokenExpired(@RequestBody JwtResponse jwtResponse) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(jwtUtils.isTokenExpired(jwtResponse.getJwtToken()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(true);
        }
    }

}

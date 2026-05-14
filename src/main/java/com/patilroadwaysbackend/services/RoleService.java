package com.patilroadwaysbackend.services;

import com.patilroadwaysbackend.customExceptions.ResourceNotFoundException;
import com.patilroadwaysbackend.modals.Permissions;
import com.patilroadwaysbackend.modals.Privilege;
import com.patilroadwaysbackend.modals.Role;
import com.patilroadwaysbackend.modals.reponses.ApiResponse;
import com.patilroadwaysbackend.modals.requesetDtos.RoleDto;

import java.util.List;
import java.util.UUID;

public interface RoleService {
    Role createRole(RoleDto roleDto);

    List<RoleDto> getAllRoles();
    List<Permissions> createPermissions(List<Permissions> permissions);
    Privilege createPrivilege(Privilege privilege);

    RoleDto getRoleByRoleName(String roleName) throws ResourceNotFoundException;

    Role updateRole(RoleDto roleDto) throws ResourceNotFoundException;

    ApiResponse<?> deleteRole(UUID roleId);

    Role findById(UUID roleId);
}

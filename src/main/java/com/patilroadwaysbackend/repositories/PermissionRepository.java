package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.Permissions;
import com.patilroadwaysbackend.modals.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permissions , UUID> {
    List<Permissions> getPermissionsByRole(Role role);
}

package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.LrItems;
import lombok.Data;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LrItemRepository extends JpaRepository<LrItems , UUID> {
}

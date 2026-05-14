package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.DriverCredit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DriverCreditRepository extends JpaRepository<DriverCredit , UUID> {

    Optional<DriverCredit> findByDriverId(UUID driverId);
}

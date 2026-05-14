package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.Truck;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TruckRepository extends JpaRepository<Truck , UUID> {
    Optional<Truck> findByTruckNumber(String truckNumber);

//    Page<Truck> findAll(Pageable pageable);

    List<Truck> findAll(Specification<Truck> spec);
}

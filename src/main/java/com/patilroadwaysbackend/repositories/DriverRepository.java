package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.Driver;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DriverRepository extends JpaRepository<Driver , UUID> {

    List<Driver> findAll(Specification<Driver> spec);
}

package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.LrInformation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LrInformationRepository extends JpaRepository<LrInformation , UUID> {

    @Query(value = "SELECT lr_number FROM lr_information ORDER BY lr_number DESC LIMIT 1", nativeQuery = true)
    String findLastLrNumber();

    List<LrInformation> findAll(Specification<LrInformation> specification);

    LrInformation getLrInformationByLrNumber(String lrNumber);

}

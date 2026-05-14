package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.LrInformation;
import com.patilroadwaysbackend.modals.LrReceived;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LrReceivedRepository extends JpaRepository<LrReceived, Long> {
    LrReceived getLrReceivedByLrInformationLrNumber(String lrNumber);
}

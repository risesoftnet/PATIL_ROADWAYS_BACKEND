package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.WhatsAppMessageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WhatsAppMessageLogRepository extends JpaRepository<WhatsAppMessageLog, Long> {
    long countByStatus(String status);
    List<WhatsAppMessageLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<WhatsAppMessageLog> findByCreatedAtBetweenAndStatus(LocalDateTime start, LocalDateTime end, String status);

}

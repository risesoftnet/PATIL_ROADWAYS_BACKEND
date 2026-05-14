package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.Memo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Range;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MemoRepository extends JpaRepository<Memo , UUID> {

    List<Memo> findAll(Specification<Memo> spec);

    @Query(value = "SELECT memo_number FROM memo ORDER BY created_at DESC LIMIT 1", nativeQuery = true)
    String findLatestMemoNumber();

    Page<Memo> findByAppUserId(UUID driverId, Pageable pageable);

    List<Memo> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    List<Memo> findByAppUserIdOrderByCreatedAtDesc(UUID driverId);

    Page<Memo> findAllByAppUserId(Pageable pageable, UUID driverId);
    @Query("FROM Memo m WHERE m.memoNumber = :memoNo")
    Memo getMemoByMemoNumber(@Param("memoNo") String memoNo);

    Memo getMemoByAppUserIdAndDate(UUID driverId, String date);
    Memo getMemoByTruckIdAndDate(UUID truckId, String date);
    List<Memo> getMemoByAppUser_Id(UUID appUserId);

    List<Memo> findByAppUserIdOrderByCreatedAtAscIdAsc(UUID id);
}

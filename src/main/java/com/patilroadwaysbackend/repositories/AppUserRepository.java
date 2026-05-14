package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.AppUser;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppUserRepository  extends JpaRepository<AppUser , UUID> {

    Optional<AppUser> getMyUserByUsername(String userName);

    Boolean existsMyUserByUsername(String username);

    Optional<AppUser> getMyUserById(UUID id);

    boolean existsMyUserById(UUID id);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE app_user 
        SET 
            whatsapp_api_key = :whatsappApiKey,
            whatsapp_session_id = :whatsappSessionId,
            whatsapp_qr = :whatsappQr
        """, nativeQuery = true)
    int updateWhatsappDetailsForAllUsers(
            @Param("whatsappApiKey") String whatsappApiKey,
            @Param("whatsappSessionId") String whatsappSessionId,
            @Param("whatsappQr") String whatsappQr
    );
    List<AppUser> findByIsLoggedInTrue();

    List<AppUser> findAll(Specification<AppUser> specification);
}

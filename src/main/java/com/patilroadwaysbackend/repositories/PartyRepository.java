package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.Party;
import jakarta.servlet.http.Part;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PartyRepository extends JpaRepository<Party , UUID> {
    List<Party> findByName(String name);

    List<Party> findAll(Specification<Party> specs);

    List<Party> findByPartType(String partyType);
}

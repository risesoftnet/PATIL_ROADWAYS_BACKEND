package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItemRepository extends JpaRepository<Item , UUID> {

    Page<Item> findAll(Pageable pageable);

    List<Item> findAll(Specification<Item> spec);

    Optional<Item> findByItemName(String itemName);
}

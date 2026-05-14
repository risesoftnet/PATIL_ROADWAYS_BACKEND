package com.patilroadwaysbackend.repositories;

import com.patilroadwaysbackend.modals.Route;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RouteRepository extends JpaRepository<Route , UUID> {

    List<Route> findAll(Specification<Route> spec);
}

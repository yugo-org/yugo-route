package com.yugo.route.repository;

import com.yugo.route.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RouteRepository extends JpaRepository<Route, UUID> {

    boolean existsByCode(String code); // Add this method

}
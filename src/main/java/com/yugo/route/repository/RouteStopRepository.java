package com.yugo.route.repository;


import com.yugo.route.model.RouteStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RouteStopRepository extends JpaRepository<RouteStop, RouteStop.RouteStopId> {

    @Query("SELECT rs FROM RouteStop rs WHERE rs.route.routeId = :routeId AND rs.stop.stopId = :stopId")
    Optional<RouteStop> findByRouteIdAndStopId(@Param("routeId") UUID routeId, @Param("stopId") UUID stopId);

    @Query("SELECT rs FROM RouteStop rs WHERE rs.route.routeId = :routeId ORDER BY rs.sequence")
    List<RouteStop> findByRouteIdOrderBySequence(@Param("routeId") UUID routeId);

    @Query("SELECT rs FROM RouteStop rs WHERE rs.route.routeId = :routeId AND rs.sequence = :sequence")
    Optional<RouteStop> findByRouteIdAndSequence(@Param("routeId") UUID routeId, @Param("sequence") Integer sequence);

    @Query("SELECT COUNT(rs) > 0 FROM RouteStop rs WHERE rs.route.routeId = :routeId AND rs.sequence = :sequence")
    boolean existsByRouteIdAndSequence(@Param("routeId") UUID routeId, @Param("sequence") Integer sequence);

    @Query("SELECT rs FROM RouteStop rs WHERE rs.stop.stopId = :stopId")
    List<RouteStop> findByStopId(@Param("stopId") UUID stopId);

    @Query("SELECT COUNT(rs) > 0 FROM RouteStop rs WHERE rs.route.routeId = :routeId AND rs.sequence = :sequence AND rs.stop.stopId <> :excludeStopId")
    boolean existsByRouteIdAndSequenceAndStopNot(@Param("routeId") UUID routeId, @Param("sequence") Integer sequence, @Param("excludeStopId") UUID excludeStopId);

    // CORRECT — traverse route → routeId
    List<RouteStop> findByRouteRouteIdInOrderByRouteRouteIdAscSequenceAsc(Collection<UUID> routeIds);
}
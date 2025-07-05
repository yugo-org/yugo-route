package com.yugo.route.repository;


import com.yugo.route.model.FareSegment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FareSegmentRepository extends JpaRepository<FareSegment, FareSegment.FareSegmentId> {

    @Query("SELECT fs FROM FareSegment fs WHERE fs.id.routeId = :routeId AND fs.id.fromStopId = :fromStopId AND fs.id.toStopId = :toStopId")
    Optional<FareSegment> findByRouteIdAndFromStopIdAndToStopId(@Param("routeId") UUID routeId,
                                                                @Param("fromStopId") UUID fromStopId,
                                                                @Param("toStopId") UUID toStopId);
}

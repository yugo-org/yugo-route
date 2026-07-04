package com.yugo.route.service;

import com.yugo.common.dto.route.FareCalculation;
import com.yugo.common.enums.UserType;
import com.yugo.route.exception.NullValueException;
import com.yugo.route.exception.ResourceNotFoundException;
import com.yugo.route.model.FareSegment;
import com.yugo.route.model.RouteStop;
import com.yugo.route.repository.FareSegmentRepository;
import com.yugo.route.repository.RouteStopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FareService {
    private final FareSegmentRepository fareSegmentRepository;
    private final RouteStopRepository routeStopRepository;

    @Transactional(readOnly = true)
    public FareCalculation calculateFare(UUID routeId, UUID fromStopId, UUID toStopId, UserType userType) {
        if (fromStopId.equals(toStopId)) {
            return FareCalculation.builder()
                    .baseFare(BigDecimal.ZERO)
                    .finalFare(BigDecimal.ZERO)
                    .discountAmount(BigDecimal.ZERO)
                    .build();
        }

        BigDecimal calculatedAmount = calculateDynamicAmount(routeId, fromStopId, toStopId);

        BigDecimal discountRate = getDiscountRate(userType);
        BigDecimal discountAmount = calculatedAmount.multiply(discountRate);
        BigDecimal finalFare = calculatedAmount.subtract(discountAmount);

        return FareCalculation.builder()
                .baseFare(calculatedAmount)
                .discountAmount(discountAmount)
                .finalFare(finalFare)
                .build();
    }


    private BigDecimal calculateDynamicAmount(UUID routeId, UUID fromStopId, UUID toStopId) {
        RouteStop fromStop = routeStopRepository.findByRouteIdAndStopId(routeId, fromStopId)
                .orElseThrow(() -> new ResourceNotFoundException("Start stop not found on route"));
        RouteStop toStop = routeStopRepository.findByRouteIdAndStopId(routeId, toStopId)
                .orElseThrow(() -> new ResourceNotFoundException("End stop not found on route"));

        var route = fromStop.getRoute();

        if ("FLAT".equalsIgnoreCase(route.getFareMode())) {
            if (route.getFlatFare() == null) {
                throw new NullValueException("Flat fare not set for route: " + routeId);
            }
            return route.getFlatFare();
        }

        // DISTANCE mode — prefer the tiered fare_segments table (realistic capped fares);
        // it holds a fare for every stop pair on the route. Look up in both orders since the
        // table stores one direction per pair.
        Optional<FareSegment> seg = fareSegmentRepository
                .findByRouteIdAndFromStopIdAndToStopId(routeId, fromStopId, toStopId);
        if (seg.isEmpty()) {
            seg = fareSegmentRepository
                    .findByRouteIdAndFromStopIdAndToStopId(routeId, toStopId, fromStopId);
        }
        if (seg.isPresent()) {
            return seg.get().getFare();
        }

        // Fallback: base_fare + distance × fare_per_km (used when no segment row exists)
        if (fromStop.getDistanceFromStart() == null || toStop.getDistanceFromStart() == null) {
            throw new NullValueException("Distance from start is not set for one or both stops.");
        }
        BigDecimal farePerKm = route.getFarePerKm() != null ? route.getFarePerKm() : BigDecimal.valueOf(2.50);
        BigDecimal distance = toStop.getDistanceFromStart().subtract(fromStop.getDistanceFromStart()).abs();
        return route.getBaseFare().add(distance.multiply(farePerKm));
    }


    private BigDecimal getDiscountRate(UserType userType) {
        return switch (userType) {
            case STUDENT, SENIOR, DISABLED -> BigDecimal.valueOf(0.45);  // 45% off
            default -> BigDecimal.ZERO;
        };
    }



}

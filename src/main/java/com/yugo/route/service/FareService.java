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

        BigDecimal baseFare = fareSegmentRepository
                .findByRouteIdAndFromStopIdAndToStopId(routeId, fromStopId, toStopId)
                .map(FareSegment::getFare)
                .orElseGet(() -> calculateDynamicAmount(routeId, fromStopId, toStopId));

        BigDecimal discountRate = getDiscountRate(userType);
        BigDecimal discountAmount = baseFare.multiply(discountRate);
        BigDecimal finalFare = baseFare.subtract(discountAmount);

        return FareCalculation.builder()
                .baseFare(baseFare)
                .discountAmount(discountAmount)
                .finalFare(finalFare)
                .build();
    }


    private BigDecimal calculateDynamicAmount(UUID routeId, UUID fromStopId, UUID toStopId) {
        RouteStop fromStop = routeStopRepository.findByRouteIdAndStopId(routeId, fromStopId)
                .orElseThrow(() -> new ResourceNotFoundException("Start stop not found on route"));
        RouteStop toStop = routeStopRepository.findByRouteIdAndStopId(routeId, toStopId)
                .orElseThrow(() -> new ResourceNotFoundException("End stop not found on route"));

        if (fromStop.getDistanceFromStart() == null || toStop.getDistanceFromStart() == null) {
            throw new NullValueException("Distance from start is not set for one or both stops.");
        }

        BigDecimal distance = toStop.getDistanceFromStart().subtract(fromStop.getDistanceFromStart()).abs();
        return fromStop.getRoute().getBaseFare().add(distance.multiply(BigDecimal.valueOf(2.5)));
    }


    private BigDecimal getDiscountRate(UserType userType) {
        return switch (userType) {
            case STUDENT, SENIOR, DISABLED -> BigDecimal.valueOf(0.45);  // 45% off
            default        -> BigDecimal.ZERO;
        };
    }



}

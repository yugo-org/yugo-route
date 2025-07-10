package com.yugo.route.service;

import com.yugo.route.dto.response.FareCalculation;
import com.yugo.route.exception.NullValueException;
import com.yugo.route.exception.ResourceNotFoundException;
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
    public FareCalculation calculateFare(UUID routeId, UUID fromStopId, UUID toStopId) {


        if (fromStopId.equals(toStopId)) {
            return new FareCalculation(BigDecimal.ZERO);
        }

        return fareSegmentRepository.findByRouteIdAndFromStopIdAndToStopId(routeId, fromStopId, toStopId)
                .map(segment -> new FareCalculation(segment.getFare()))
                .orElseGet(() -> calculateDynamicFare(routeId, fromStopId, toStopId));
    }

    private FareCalculation calculateDynamicFare(UUID routeId, UUID fromStopId, UUID toStopId) {
        RouteStop fromStop = routeStopRepository.findByRouteIdAndStopId(routeId, fromStopId)
                .orElseThrow(() -> new ResourceNotFoundException("Start stop not found on route"));

        RouteStop toStop = routeStopRepository.findByRouteIdAndStopId(routeId, toStopId)
                .orElseThrow(() -> new ResourceNotFoundException("End stop not found on route"));

        if (fromStop.getDistanceFromStart() == null || toStop.getDistanceFromStart() == null) {
            throw new NullValueException("Distance from start is not set for one or both stops.");
        }

        BigDecimal distance = toStop.getDistanceFromStart().subtract(fromStop.getDistanceFromStart()).abs();
        BigDecimal fare = fromStop.getRoute().getBaseFare()
                .add(distance.multiply(BigDecimal.valueOf(2.5))); // NPR 2.5/km

        return new FareCalculation(fare);
    }
}

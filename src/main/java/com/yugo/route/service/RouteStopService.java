package com.yugo.route.service;

import com.yugo.route.dto.request.AddStopToRouteRequest;
import com.yugo.route.dto.response.RouteStopResponse;
import com.yugo.route.exception.ResourceNotFoundException;
import com.yugo.route.model.*;
import com.yugo.route.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RouteStopService {
    private final RouteStopRepository routeStopRepository;
    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;

    @Transactional
    public RouteStopResponse addStopToRoute(UUID routeId, AddStopToRouteRequest request) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found"));

        Stop stop = stopRepository.findById(request.getStopId())
                .orElseThrow(() -> new ResourceNotFoundException("Stop not found"));

        RouteStop routeStop = new RouteStop();
        routeStop.setRoute(route);
        routeStop.setStop(stop);
        routeStop.setSequence(request.getSequence());
        routeStop.setDistanceFromStart(BigDecimal.valueOf(request.getDistanceFromStart()));

        routeStop = routeStopRepository.save(routeStop);

        return mapToResponse(routeStop);
    }


    public List<RouteStopResponse> getRouteStops(UUID routeId) {
        if (!routeRepository.existsById(routeId)) {
            throw new ResourceNotFoundException("Route not found");
        }
        return routeStopRepository.findByRouteIdOrderBySequence(routeId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private RouteStopResponse mapToResponse(RouteStop routeStop) {
        RouteStopResponse response = new RouteStopResponse();
        response.setRouteId(routeStop.getRoute().getRouteId());
        response.setStopId(routeStop.getStop().getStopId());
        response.setSequence(routeStop.getSequence());
        response.setDistanceFromStart(routeStop.getDistanceFromStart());
        return response;
    }

    public void removeStopFromRoute(UUID routeId, UUID stopId) {
        RouteStop routeStop = routeStopRepository.findByRouteIdAndStopId(routeId, stopId)
                .orElseThrow(() -> new ResourceNotFoundException("Stop not found in the specified route"));

        routeStopRepository.delete(routeStop);
    }
}
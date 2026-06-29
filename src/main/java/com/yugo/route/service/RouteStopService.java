package com.yugo.route.service;

import com.yugo.common.dto.route.AddStopToRouteRequest;
import com.yugo.common.dto.route.RouteResponse;
import com.yugo.common.dto.route.RouteWithStopsResponse;
import com.yugo.common.dto.route.RouteStopResponse;
import com.yugo.route.dto.request.UpdateRouteStopRequest;
import com.yugo.route.dto.request.filter.RouteFilterRequest;
import com.yugo.route.dto.response.RouteStopDetailResponse;
import com.yugo.route.exception.ResourceNotFoundException;
import com.yugo.route.mapper.RouteMapper;
import com.yugo.route.model.*;
import com.yugo.route.repository.*;
import com.yugo.route.spec.RouteSpecification;
import jakarta.validation.ValidationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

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

    @Transactional(readOnly = true)
    public Page<RouteWithStopsResponse> getRoutesWithStops(Pageable pageable, RouteFilterRequest filter) {

        // 1. Paginated + filtered route fetch
        Page<Route> routePage = routeRepository.findAll(
                RouteSpecification.withFilter(filter), pageable);

        if (routePage.isEmpty()) {
            return Page.empty(pageable);
        }

        // 2. Collect route IDs from this page only
        List<UUID> routeIds = routePage.getContent().stream()
                .map(Route::getRouteId)
                .toList();

        // 3. ONE query for all stops across all routes on this page
        List<RouteStop> allStops = routeStopRepository
                .findByRouteRouteIdInOrderByRouteRouteIdAscSequenceAsc(routeIds);

        // 4. Group stops by routeId
        Map<UUID, List<RouteStopResponse>> stopsByRoute = allStops.stream()
                .collect(Collectors.groupingBy(
                        rs -> rs.getRoute().getRouteId(),   // navigate through the Route object
                        Collectors.mapping(this::mapToCommonResponse, Collectors.toList())
                ));

        // 5. Map to response, preserving page metadata
        return routePage.map(route -> new RouteWithStopsResponse(
                RouteMapper.fromEntity(route),
                stopsByRoute.getOrDefault(route.getRouteId(), List.of())
        ));
    }

    private RouteStopResponse mapToCommonResponse(RouteStop routeStop) {
        RouteStopResponse response = new RouteStopResponse();
        response.setRouteId(routeStop.getRoute().getRouteId());
        response.setStopName(routeStop.getStop().getName());
        response.setStopId(routeStop.getStop().getStopId());
        response.setSequence(routeStop.getSequence());
        response.setDistanceFromStart(routeStop.getDistanceFromStart());
        return response;
    }

    private RouteStopResponse mapToResponse(RouteStop routeStop) {
        RouteStopResponse response = new RouteStopResponse();
        response.setStopName(routeStop.getStop().getName());
        response.setRouteId(routeStop.getRoute().getRouteId());
        response.setStopId(routeStop.getStop().getStopId());
        response.setSequence(routeStop.getSequence());
        response.setDistanceFromStart(routeStop.getDistanceFromStart());
        return response;
    }

    /**
     * Internal endpoint for yugo-routing graph build.
     * Returns every route-stop entry with full stop coordinates and distanceFromPrevKm.
     */
    public List<RouteStopDetailResponse> getAllRouteStopsDetailed() {
        List<Route> routes = routeRepository.findAll();
        List<RouteStopDetailResponse> result = new ArrayList<>();

        for (Route route : routes) {
            List<RouteStop> stops = routeStopRepository.findByRouteIdOrderBySequence(route.getRouteId());
            BigDecimal prevDist = BigDecimal.ZERO;

            for (int i = 0; i < stops.size(); i++) {
                RouteStop rs = stops.get(i);
                BigDecimal distFromStart = rs.getDistanceFromStart() != null ? rs.getDistanceFromStart() : BigDecimal.ZERO;
                double distFromPrevKm = i == 0 ? 0.0 : distFromStart.subtract(prevDist).doubleValue();
                prevDist = distFromStart;

                double lat = rs.getStop().getLocation() != null ? rs.getStop().getLocation().getY() : 0.0;
                double lon = rs.getStop().getLocation() != null ? rs.getStop().getLocation().getX() : 0.0;

                result.add(RouteStopDetailResponse.builder()
                        .routeId(route.getRouteId())
                        .routeCode(route.getCode())
                        .stopId(rs.getStop().getStopId())
                        .stopName(rs.getStop().getName())
                        .lat(lat)
                        .lon(lon)
                        .sequence(rs.getSequence() != null ? rs.getSequence() : i)
                        .distanceFromPrevKm(distFromPrevKm)
                        .build());
            }
        }
        return result;
    }

    /**
     * Internal endpoint for yugo-tracking segment detection.
     * Returns stops for a route with their GPS coordinates.
     */
    public List<RouteStopDetailResponse> getStopsDetailedByRoute(UUID routeId) {
        List<RouteStop> stops = routeStopRepository.findByRouteIdOrderBySequence(routeId);
        BigDecimal prevDist = BigDecimal.ZERO;
        List<RouteStopDetailResponse> result = new ArrayList<>();

        for (int i = 0; i < stops.size(); i++) {
            RouteStop rs = stops.get(i);
            BigDecimal distFromStart = rs.getDistanceFromStart() != null ? rs.getDistanceFromStart() : BigDecimal.ZERO;
            double distFromPrevKm = i == 0 ? 0.0 : distFromStart.subtract(prevDist).doubleValue();
            prevDist = distFromStart;

            double lat = rs.getStop().getLocation() != null ? rs.getStop().getLocation().getY() : 0.0;
            double lon = rs.getStop().getLocation() != null ? rs.getStop().getLocation().getX() : 0.0;

            result.add(RouteStopDetailResponse.builder()
                    .routeId(rs.getRoute().getRouteId())
                    .routeCode(rs.getRoute().getCode())
                    .stopId(rs.getStop().getStopId())
                    .stopName(rs.getStop().getName())
                    .lat(lat)
                    .lon(lon)
                    .sequence(rs.getSequence() != null ? rs.getSequence() : i)
                    .distanceFromPrevKm(distFromPrevKm)
                    .build());
        }
        return result;
    }

    public void removeStopFromRoute(UUID routeId, UUID stopId) {
        RouteStop routeStop = routeStopRepository.findByRouteIdAndStopId(routeId, stopId)
                .orElseThrow(() -> new ResourceNotFoundException("Stop not found in the specified route"));
        routeStopRepository.delete(routeStop);
    }

    @Transactional
    public RouteStopResponse updateRouteStop(UUID routeId, UUID stopId, UpdateRouteStopRequest req) {
        RouteStop rs = routeStopRepository.findByRouteIdAndStopId(routeId, stopId)
                .orElseThrow(() -> new ResourceNotFoundException("Stop " + stopId + " not on route " + routeId));

        if (req.getSequence() != null) {
            boolean seqTaken = routeStopRepository.existsByRouteIdAndSequenceAndStopNot(routeId, req.getSequence(), stopId);
            if (seqTaken) {
                throw new ValidationException("Sequence " + req.getSequence() + " already used by another stop on this route");
            }
            rs.setSequence(req.getSequence());
        }
        if (req.getDistanceFromStart() != null) {
            rs.setDistanceFromStart(BigDecimal.valueOf(req.getDistanceFromStart()));
        }

        rs = routeStopRepository.save(rs);
        return mapToResponse(rs);
    }

    public RouteWithStopsResponse getRouteStopsByRouteId(UUID routeId) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found"));

        List<RouteStopResponse> stops = routeStopRepository.findByRouteIdOrderBySequence(routeId).stream()
                .map(this::mapToCommonResponse)
                .collect(Collectors.toList());

        return new RouteWithStopsResponse(RouteMapper.fromEntity(route), stops);
    }
}
package com.yugo.route.service;

import com.yugo.common.dto.route.CreateRouteRequest;
import com.yugo.common.dto.route.StopDTO;
import com.yugo.route.dto.request.UpdateRouteRequest;
import com.yugo.route.dto.request.filter.RouteFilterRequest;
import com.yugo.route.dto.response.RouteSummaryResponse;
import com.yugo.route.exception.ResourceNotFoundException;
import com.yugo.route.mapper.RouteMapper;
import com.yugo.route.model.Route;
import com.yugo.route.model.Stop;
import com.yugo.route.repository.RouteRepository;
import com.yugo.route.repository.RouteStopRepository;
import com.yugo.route.spec.RouteSpecification;
import jakarta.validation.ValidationException;
import com.yugo.common.dto.route.RouteResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RouteService {
    private final RouteRepository routeRepository;
    private final RouteStopRepository routeStopRepository;
    private final ModelMapper modelMapper;

    private static final GeometryFactory GF = new GeometryFactory(new PrecisionModel(), 4326);

    @Transactional
    public RouteResponse createRoute(CreateRouteRequest request) {
        if (routeRepository.existsByCode(request.getCode())) {
            throw new ValidationException("Route code already exists");
        }

        Route route = modelMapper.map(request, Route.class);
        route = routeRepository.save(route);
        log.info("Created route: {}", route.getCode());
        return RouteMapper.fromEntity(route, 0);
    }

    public Page<RouteSummaryResponse> getAllRoutes(Pageable pageable, RouteFilterRequest filter) {
        Specification<Route> spec = RouteSpecification.withFilter(filter);
        Page<Route> page = routeRepository.findAll(spec, pageable);

        List<UUID> routeIds = page.getContent().stream().map(Route::getRouteId).toList();
        Map<UUID, Integer> counts = routeStopRepository.countByRouteIds(routeIds).stream()
                .collect(Collectors.toMap(
                        row -> (UUID) row[0],
                        row -> ((Long) row[1]).intValue()
                ));

        return page.map(r -> RouteMapper.toSummary(r, counts.getOrDefault(r.getRouteId(), 0)));
    }

    @Transactional(readOnly = true)
    public RouteResponse getRouteById(UUID routeId) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found: " + routeId));
        int stopCount = routeStopRepository.countByRouteRouteId(routeId);
        return RouteMapper.fromEntity(route, stopCount);
    }

    @Transactional
    public RouteResponse updateRoute(UUID routeId, UpdateRouteRequest req) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found: " + routeId));

        if (req.getName() != null) route.setName(req.getName());
        if (req.getBaseFare() != null) route.setBaseFare(req.getBaseFare());
        if (req.getFarePerKm() != null) route.setFarePerKm(req.getFarePerKm());
        if (req.getIsActive() != null) route.setIsActive(req.getIsActive());

        if (req.getFareMode() != null) {
            route.setFareMode(req.getFareMode());
        }
        if (req.getFlatFare() != null) {
            route.setFlatFare(req.getFlatFare());
        }

        // Validate FLAT mode has a fare
        if ("FLAT".equals(route.getFareMode()) && route.getFlatFare() == null) {
            throw new ValidationException("flatFare is required when fareMode is FLAT");
        }

        if (req.getPath() != null && req.getPath().size() >= 2) {
            route.setPath(buildLineString(req.getPath()));
        }

        route = routeRepository.save(route);
        log.info("Updated route {}: {}", routeId, route.getCode());
        return RouteMapper.fromEntity(route, routeStopRepository.countByRouteRouteId(routeId));
    }

    @Transactional
    public RouteResponse setActive(UUID routeId, boolean active) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found: " + routeId));
        route.setIsActive(active);
        route = routeRepository.save(route);
        log.info("Route {} set active={}", routeId, active);
        return RouteMapper.fromEntity(route, routeStopRepository.countByRouteRouteId(routeId));
    }

    private LineString buildLineString(List<List<Double>> coords) {
        Coordinate[] coordinates = coords.stream()
                .map(pair -> new Coordinate(pair.get(0), pair.get(1)))
                .toArray(Coordinate[]::new);
        return GF.createLineString(coordinates);
    }

    private StopDTO convertStopToResponse(Stop stop) {
        if (stop == null) return null;
        return StopDTO.builder()
                .stopId(stop.getStopId())
                .code(stop.getCode())
                .name(stop.getName())
                .landmark(stop.getLandmark())
                .latitude(stop.getLocation() != null ? stop.getLocation().getY() : null)
                .longitude(stop.getLocation() != null ? stop.getLocation().getX() : null)
                .build();
    }
}

package com.yugo.route.service;

import com.yugo.common.dto.route.CreateRouteRequest;
import com.yugo.common.dto.route.StopDTO;
import com.yugo.route.mapper.RouteMapper;
import com.yugo.route.model.Route;
import com.yugo.route.model.Stop;
import com.yugo.route.repository.RouteRepository;
import com.yugo.route.repository.RouteStopRepository;
import jakarta.validation.ValidationException;
import com.yugo.common.dto.route.RouteResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RouteService {
    private final RouteRepository routeRepository;
    private final RouteStopRepository routeStopRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public RouteResponse createRoute(CreateRouteRequest request) {
        if (routeRepository.existsByCode(request.getCode())) {
            throw new ValidationException("Route code already exists");
        }

        Route route = modelMapper.map(request, Route.class);
        route = routeRepository.save(route);
        log.info("Created route: {}", route.getCode());
        return RouteMapper.fromEntity(route);
    }

    public List<RouteResponse> getAllRoutes() {
        List<Route> routes = routeRepository.findAll();
        if (routes.isEmpty()) {
            log.warn("No routes found");
            return List.of();
        }
        log.info("Retrieved {} routes", routes.size());
        return routes.stream()
                .map(RouteMapper::fromEntity)
                .collect(Collectors.toList());
    }

    public List<StopDTO> getRouteStops(UUID routeId) {
        return routeStopRepository.findByRouteIdOrderBySequence(routeId).stream()
                .map(routeStop -> convertStopToResponse(routeStop.getStop()))
                .collect(Collectors.toList());
    }

    @Transactional
    public RouteResponse getRouteById(UUID routeId) {
        return routeRepository.findById(routeId)
                .map(RouteMapper::fromEntity)
                .orElseThrow(() -> new ValidationException("Route not found"));
    }

    private StopDTO convertStopToResponse(Stop stop) {
        if (stop == null) {
            return null;
        }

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
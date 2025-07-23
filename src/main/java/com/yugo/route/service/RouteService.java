package com.yugo.route.service;

import com.yugo.route.dto.request.CreateRouteRequest;
import com.yugo.route.dto.response.RouteResponse;
import com.yugo.route.dto.response.StopResponseInternal;
import com.yugo.route.model.Route;
import com.yugo.route.repository.RouteRepository;
import com.yugo.route.repository.RouteStopRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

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
        return RouteResponse.fromEntity(route);
    }

    public List<RouteResponse> getAllRoutes() {
        return routeRepository.findAll().stream()
                .map(RouteResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<StopResponseInternal> getRouteStops(UUID routeId) {
        return routeStopRepository.findByRouteIdOrderBySequence(routeId).stream()
                .map(routeStop -> StopResponseInternal.fromEntity(routeStop.getStop()))
                .collect(Collectors.toList());
    }


}
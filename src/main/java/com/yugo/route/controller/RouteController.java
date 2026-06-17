package com.yugo.route.controller;


import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yugo.common.dto.route.CreateRouteRequest;
import com.yugo.common.dto.route.RouteResponse;
import com.yugo.common.dto.route.RouteWithStopsResponse;
import com.yugo.route.service.RouteService;
import com.yugo.route.service.RouteStopService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/routes")
@RequiredArgsConstructor
@Tag(name = "Routes", description = "Public route data and admin route management.")
public class RouteController {
    private final RouteService routeService;
    private final RouteStopService routeStopService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create route", description = "Creates a new transport route. ADMIN only.", security = @SecurityRequirement(name = "bearerAuth"))
    public RouteResponse createRoute(
            @Valid @RequestBody CreateRouteRequest request) {
        return routeService.createRoute(request);
    }

    @GetMapping
    @Operation(summary = "List all routes", description = "Returns all available transport routes. Public.")
    public List<RouteResponse> getAllRoutes() {
        return routeService.getAllRoutes();
    }

    @GetMapping("/{routeId}")
    @Operation(summary = "Get route by ID", description = "Returns details of a specific route. Public.")
    public RouteResponse getRouteById(
            @RequestParam UUID routeId) {
        return routeService.getRouteById(routeId);
    }

    @GetMapping("/with-stops")
    @Operation(summary = "Get all routes with stops", description = "Returns all routes with their ordered stop list. Public.")
    public List<RouteWithStopsResponse> getRoutesWithStops() {
        return routeStopService.getRoutesWithStops();
    }

    @GetMapping("/{routeId}/with-stops")
    @Operation(summary = "Get route with stops by ID", description = "Returns a specific route with its ordered stop list. Public.")
    public RouteWithStopsResponse getRouteStopsByRouteId(
            @PathVariable UUID routeId) {
        return routeStopService.getRouteStopsByRouteId(routeId);
    }
}

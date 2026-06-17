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
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/routes")
@RequiredArgsConstructor
@Tag(name = "Routes", description = "APIs for managing transport routes")

public class RouteController {
    private final RouteService routeService;
    private final RouteStopService routeStopService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Schema(
            name = "CreateRoute",
            description = "Creates a new transport route with the specified details"
    )
    public RouteResponse createRoute(
            @Valid @RequestBody CreateRouteRequest request) {
        return routeService.createRoute(request);
    }

    @GetMapping
    @Schema(
            name = "GetAllRoutes",
            description = "Retrieves a list of all available transport routes"
    )
    public List<RouteResponse> getAllRoutes() {
        return routeService.getAllRoutes();
    }

    @GetMapping("/{routeId}")
    @Schema(
            name = "GetRouteById",
            description = "Retrieves details of a specific transport route by its ID"
    )
    public RouteResponse getRouteById(
            @RequestParam UUID routeId) {
        return routeService.getRouteById(routeId);
    }


    @GetMapping("/with-stops")
    @Operation(
            summary = "Get Route Stops",
            description = "Retrieves all stops associated with all the routes route in the order they appear on the route."
    )
    public List<RouteWithStopsResponse> getRoutesWithStops() {
        return routeStopService.getRoutesWithStops();
    }

    @GetMapping("/{routeId}/with-stops")
    @Operation(
            summary = "Get Route Stops by Route ID",
            description = "Retrieves all stops associated with a specific route in the order they appear on the route."
    )
    public RouteWithStopsResponse getRouteStopsByRouteId(
            @PathVariable UUID routeId) {
        return routeStopService.getRouteStopsByRouteId(routeId);
    }

}
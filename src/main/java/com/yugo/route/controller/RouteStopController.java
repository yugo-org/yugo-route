package com.yugo.route.controller;

import com.yugo.common.dto.route.AddStopToRouteRequest;
import com.yugo.common.dto.route.RouteStopResponse;
import com.yugo.route.dto.request.UpdateRouteStopRequest;
import com.yugo.route.service.RouteStopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/routes")
@RequiredArgsConstructor
@Tag(name = "Route Stops", description = "Manage stops on a route.")
public class RouteStopController {
    private final RouteStopService routeStopService;

    @GetMapping("/stops")
    @Operation(hidden = true)
    public List<RouteStopResponse> getAllRouteStops() {
        return routeStopService.getAllRouteStops();
    }

    @GetMapping("/{routeId}/stops")
    @Operation(
            summary = "Get stops for a route",
            description = "Returns ordered stops for a specific route. Public.")
    public List<RouteStopResponse> getRouteStops(@PathVariable UUID routeId) {
        return routeStopService.getRouteStops(routeId);
    }

    @PostMapping("/{routeId}/stops")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Add stop to route",
            description = "Adds a stop to a route at a defined sequence position. ADMIN only.",
            security = @SecurityRequirement(name = "bearerAuth"))
    public RouteStopResponse addStopToRoute(
            @PathVariable UUID routeId,
            @Valid @RequestBody AddStopToRouteRequest request) {
        return routeStopService.addStopToRoute(routeId, request);
    }

    @PatchMapping("/{routeId}/stops/{stopId}")
    @Operation(
            summary = "Update stop on route",
            description = "Updates sequence and/or distance-from-start for a stop on a route. ADMIN only.",
            security = @SecurityRequirement(name = "bearerAuth"))
    public RouteStopResponse updateRouteStop(
            @PathVariable UUID routeId,
            @PathVariable UUID stopId,
            @Valid @RequestBody UpdateRouteStopRequest request) {
        return routeStopService.updateRouteStop(routeId, stopId, request);
    }

    @DeleteMapping("/{routeId}/stops/{stopId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Remove stop from route",
            description = "Removes a stop from a route's stop list. ADMIN only.",
            security = @SecurityRequirement(name = "bearerAuth"))
    public void removeStopFromRoute(
            @PathVariable UUID routeId,
            @PathVariable UUID stopId) {
        routeStopService.removeStopFromRoute(routeId, stopId);
    }
}
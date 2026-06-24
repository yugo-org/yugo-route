package com.yugo.route.controller;

import com.yugo.common.dto.route.CreateRouteRequest;
import com.yugo.common.dto.route.RouteResponse;
import com.yugo.common.dto.route.RouteWithStopsResponse;
import com.yugo.route.dto.request.UpdateRouteRequest;
import com.yugo.route.service.RouteService;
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
@Tag(name = "Routes", description = "Public route data and admin route management.")
public class RouteController {
    private final RouteService routeService;
    private final RouteStopService routeStopService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create route", description = "Creates a new transport route. ADMIN only.",
               security = @SecurityRequirement(name = "bearerAuth"))
    public RouteResponse createRoute(@Valid @RequestBody CreateRouteRequest request) {
        return routeService.createRoute(request);
    }

    @GetMapping
    @Operation(summary = "List all routes", description = "Returns all transport routes. Public.")
    public List<RouteResponse> getAllRoutes() {
        return routeService.getAllRoutes();
    }

    @GetMapping("/{routeId}")
    @Operation(summary = "Get route by ID", description = "Returns details of a specific route. Public.")
    public RouteResponse getRouteById(@PathVariable UUID routeId) {
        return routeService.getRouteById(routeId);
    }

    @PatchMapping("/{routeId}")
    @Operation(summary = "Update route", description = "Partially updates route metadata, fare settings or path. ADMIN only.",
               security = @SecurityRequirement(name = "bearerAuth"))
    public RouteResponse updateRoute(@PathVariable UUID routeId,
                                     @Valid @RequestBody UpdateRouteRequest request) {
        return routeService.updateRoute(routeId, request);
    }

    @PatchMapping("/{routeId}/activate")
    @Operation(summary = "Activate route", description = "Sets route isActive=true. ADMIN only.",
               security = @SecurityRequirement(name = "bearerAuth"))
    public RouteResponse activateRoute(@PathVariable UUID routeId) {
        return routeService.setActive(routeId, true);
    }

    @PatchMapping("/{routeId}/deactivate")
    @Operation(summary = "Deactivate route", description = "Sets route isActive=false — hides it from passengers without deleting history. ADMIN only.",
               security = @SecurityRequirement(name = "bearerAuth"))
    public RouteResponse deactivateRoute(@PathVariable UUID routeId) {
        return routeService.setActive(routeId, false);
    }

    @GetMapping("/with-stops")
    @Operation(summary = "Get all routes with stops", description = "Returns all routes with their ordered stop list. Public.")
    public List<RouteWithStopsResponse> getRoutesWithStops() {
        return routeStopService.getRoutesWithStops();
    }

    @GetMapping("/{routeId}/with-stops")
    @Operation(summary = "Get route with stops", description = "Returns a specific route with its ordered stop list. Public.")
    public RouteWithStopsResponse getRouteStopsByRouteId(@PathVariable UUID routeId) {
        return routeStopService.getRouteStopsByRouteId(routeId);
    }
}

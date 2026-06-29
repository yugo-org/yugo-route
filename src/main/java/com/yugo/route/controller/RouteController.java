package com.yugo.route.controller;

import com.yugo.common.dto.route.CreateRouteRequest;
import com.yugo.common.dto.route.RouteResponse;
import com.yugo.common.dto.route.RouteWithStopsResponse;
import com.yugo.route.dto.request.UpdateRouteRequest;
import com.yugo.route.dto.request.filter.RouteFilterRequest;
import com.yugo.route.dto.response.RouteSummaryResponse;
import com.yugo.route.service.RouteService;
import com.yugo.route.service.RouteStopService;
import feign.Response;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    @Operation(summary = "List all routes with pagination", description = "Returns all transport routes. Public.")
    public ResponseEntity<Page<RouteSummaryResponse>> getAllRoutes(
            @PageableDefault(size = 20, sort = "code", direction = Sort.Direction.ASC) Pageable pageable,
            @ModelAttribute RouteFilterRequest filter) {

        return ResponseEntity.ok(routeService.getAllRoutes(pageable, filter));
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
    @Operation(summary = "Get all routes with stops")
    public ResponseEntity<Page<RouteWithStopsResponse>> getRoutesWithStops(
            @PageableDefault(size = 20, sort = "code", direction = Sort.Direction.ASC) Pageable pageable,
            @ModelAttribute RouteFilterRequest filter) {

        return ResponseEntity.ok(routeStopService.getRoutesWithStops(pageable, filter));
    }

    @GetMapping("/{routeId}/with-stops")
    @Operation(summary = "Get route with stops", description = "Returns a specific route with its ordered stop list. Public.")
    public RouteWithStopsResponse getRouteStopsByRouteId(@PathVariable UUID routeId) {
        return routeStopService.getRouteStopsByRouteId(routeId);
    }
}

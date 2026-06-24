package com.yugo.route.controller;

import com.yugo.common.dto.route.AddStopToRouteRequest;
import com.yugo.common.dto.route.RouteStopResponse;
import com.yugo.route.dto.request.UpdateRouteStopRequest;
import com.yugo.route.dto.response.RouteStopDetailResponse;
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
@RequestMapping("/api/v1/routes/")
@RequiredArgsConstructor
@Tag(
        name = "Route Stops",
        description = "APIs for managing stops on a transport route"
)
public class RouteStopController {
    private final RouteStopService routeStopService;

    @GetMapping("stops")
    @Operation(
            summary = "Get all routs stops detailed",
            description = "Fetches all the route and stops in one detailed"
    )
    public List<RouteStopDetailResponse> getAllRouteStopsDetailed() {
        return routeStopService.getAllRouteStopsDetailed();
    }

    @GetMapping("/stops/{routeId}")
    @Operation(
            summary = "Get all stops detailed by route id",
            description = "Fetches all the stops in one detailed by route id"
    )
    public List<RouteStopDetailResponse> getStopsByRoute(@PathVariable UUID routeId) {
        return routeStopService.getStopsDetailedByRoute(routeId);
    }


    @GetMapping("{routeId}/stops")
    @Operation(
            summary = "Get Stops on Route",
            description = "Retrieves all stops associated with a specific route."
    )
    public List<RouteStopResponse> getRouteStops(
            @PathVariable UUID routeId) {
        return routeStopService.getRouteStops(routeId);

    }

    @PostMapping("{routeId}/stops")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Add Stop to Route",
            description = "Adds a stop to a specific route at a defined sequence position. ADMIN only.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public RouteStopResponse addStopToRoute(
            @PathVariable UUID routeId,
            @Valid @RequestBody AddStopToRouteRequest request) {

        return routeStopService.addStopToRoute(routeId, request);
    }

    @PatchMapping("{routeId}/stops/{stopId}")
    @Operation(summary = "Update stop position on route",
               description = "Updates a stop's sequence order and/or distance-from-start on a route. ADMIN only.",
               security = @SecurityRequirement(name = "bearerAuth"))
    public RouteStopResponse updateRouteStop(
            @PathVariable UUID routeId,
            @PathVariable UUID stopId,
            @Valid @RequestBody UpdateRouteStopRequest request) {
        return routeStopService.updateRouteStop(routeId, stopId, request);
    }

    @DeleteMapping("{routeId}/stops/{stopId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove stop from route",
               description = "Removes a stop from a route's stop list. ADMIN only.",
               security = @SecurityRequirement(name = "bearerAuth"))
    public void removeStopFromRoute(
            @PathVariable UUID routeId,
            @PathVariable UUID stopId) {
        routeStopService.removeStopFromRoute(routeId, stopId);
    }
}

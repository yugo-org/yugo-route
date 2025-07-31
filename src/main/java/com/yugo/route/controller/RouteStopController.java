package com.yugo.route.controller;

import com.yugo.common.dto.route.RouteWithStopsResponse;
import com.yugo.common.dto.route.RouteStopResponse;
import com.yugo.route.dto.request.AddStopToRouteRequest;
import com.yugo.route.service.RouteStopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/routes/{routeId}/stops")
@RequiredArgsConstructor
@Tag(
        name = "Route Stops",
        description = "APIs for managing stops on a transport route"
)
public class RouteStopController {
    private final RouteStopService routeStopService;

    @GetMapping
    @Operation(
            summary = "Get Stops on Route",
            description = "Retrieves all stops associated with a specific route."
    )
    public List<RouteStopResponse> getRouteStops(
            @PathVariable UUID routeId) {
        return routeStopService.getRouteStops(routeId);

    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Add Stop to Route",
            description = "Adds a stop to a specific route with a defined sequence. " +
                    "The stop will be added at the specified position in the route's stop list."
    )
    public RouteStopResponse addStopToRoute(
            @PathVariable UUID routeId,
            @Valid @RequestBody AddStopToRouteRequest request) {

        return routeStopService.addStopToRoute(routeId, request);
    }

    @DeleteMapping("/{stopId}")
    @ResponseStatus(HttpStatus.GONE)
    @Operation(
            summary = "Remove Stop from Route",
            description = "Removes a stop from a specific route. The stop will be removed from the route's stop list."
    )
    public void removeStopFromRoute(
            @PathVariable UUID routeId,
            @PathVariable UUID stopId) {
        routeStopService.removeStopFromRoute(routeId, stopId);
    }
}

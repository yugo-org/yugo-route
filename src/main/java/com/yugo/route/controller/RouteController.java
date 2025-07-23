package com.yugo.route.controller;


import com.yugo.route.dto.request.CreateRouteRequest;
import com.yugo.route.dto.response.RouteResponse;
import com.yugo.route.dto.response.StopResponseInternal;
import com.yugo.route.service.RouteService;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
@Tag(name = "Routes", description = "APIs for managing transport routes")

public class RouteController {
    private final RouteService routeService;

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

//    @GetMapping("/{routeId}/stops")
//    @Schema(
//            name = "GetRouteById",
//            description = "Retrieves details of a specific transport route stops by its ID"
//    )
//    public List<StopResponseInternal> getRouteStopsById(
//            @RequestParam UUID routeId) {
//        return routeService.getRouteStops(routeId);
//    }
}
package com.yugo.route.controller;

import com.yugo.common.dto.route.StopDTO;
import com.yugo.route.exception.ResourceNotFoundException;
import com.yugo.route.model.Stop;
import com.yugo.route.service.StopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stops")
@RequiredArgsConstructor
@Tag(
        name = "Stops",
        description = "APIs for managing bus stops and finding nearest stops"
)
public class StopController {
    private final StopService stopService;

    @GetMapping("/nearest")
    @Operation(
            summary = "Find Nearest Stop",
            description = "Finds the nearest bus stop to the given latitude and longitude, optionally filtered by route ID."
    )
    public StopDTO findNearestStop(
            @RequestParam @Parameter(description = "Latitude", example = "27.7065") double lat,
            @RequestParam @Parameter(description = "Longitude", example = "85.3154") double lon,
            @RequestParam(required = false) @Parameter(description = "Optional route ID filter") UUID routeId) {

        return stopService.findNearestStop(lat, lon, routeId)
                .map(this::convertStopToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No stops found near the specified location"));
    }

    @GetMapping
    @Operation(
            summary = "Get All Stops",
            description = "Returns a list of all available bus stops."
    )
    public List<StopDTO> getAllStops() {
        return stopService.getAllStops();
    }

    @PostMapping
    @Operation(
            summary = "Create Stop",
            description = "Creates a new bus stop. ADMIN only.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public StopDTO createStop(@RequestBody StopDTO stopRequest) {
        return stopService.createStop(stopRequest);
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
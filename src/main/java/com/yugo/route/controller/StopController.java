package com.yugo.route.controller;

import com.yugo.common.dto.route.StopDTO;
import com.yugo.route.dto.request.UpdateStopRequest;
import com.yugo.route.dto.request.filter.StopFilterRequest;
import com.yugo.route.exception.ResourceNotFoundException;
import com.yugo.route.model.Stop;
import com.yugo.route.service.StopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stops")
@RequiredArgsConstructor
@Tag(name = "Stops", description = "Bus stop management and geo-search.")
public class StopController {
    private final StopService stopService;

    @GetMapping("/nearest")
    @Operation(summary = "Find nearest stop",
               description = "Finds the nearest bus stop to a GPS coordinate, optionally filtered by route.")
    public StopDTO findNearestStop(
            @RequestParam @Parameter(description = "Latitude", example = "27.7065") double lat,
            @RequestParam @Parameter(description = "Longitude", example = "85.3154") double lon,
            @RequestParam(required = false) @Parameter(description = "Optional route filter") UUID routeId) {

        return stopService.findNearestStop(lat, lon, routeId)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("No stops found near the given location"));
    }

    @GetMapping
    @Operation(summary = "List all stops with pagination and filters", description = "Returns all bus stops ordered by code. Public.")
    public ResponseEntity<Page<StopDTO>> getAllStops(
            @PageableDefault(size = 20, sort = "code", direction = Sort.Direction.ASC) Pageable pageable,
            @ModelAttribute(name = "filter") StopFilterRequest filter

            ) {
        return ResponseEntity.ok(stopService.getAllStops(pageable, filter));
    }

    @GetMapping("/{stopId}")
    @Operation(summary = "Get stop by ID", description = "Returns a single stop with location. Public.")
    public StopDTO getStopById(@PathVariable UUID stopId) {
        return stopService.getById(stopId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create stop", description = "Creates a new bus stop. ADMIN only.",
               security = @SecurityRequirement(name = "bearerAuth"))
    public StopDTO createStop(@Valid @RequestBody StopDTO stopRequest) {
        return stopService.createStop(stopRequest);
    }

    @PatchMapping("/{stopId}")
    @Operation(summary = "Update stop",
               description = "Partially updates a stop's name, landmark, GPS location, detection radius or class. ADMIN only.",
               security = @SecurityRequirement(name = "bearerAuth"))
    public StopDTO updateStop(@PathVariable UUID stopId,
                              @Valid @RequestBody UpdateStopRequest request) {
        return stopService.updateStop(stopId, request);
    }

    @DeleteMapping("/{stopId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete stop",
               description = "Permanently deletes a stop. Rejected if the stop is still assigned to any route. ADMIN only.",
               security = @SecurityRequirement(name = "bearerAuth"))
    public void deleteStop(@PathVariable UUID stopId) {
        stopService.deleteStop(stopId);
    }

    private StopDTO toDto(Stop stop) {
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

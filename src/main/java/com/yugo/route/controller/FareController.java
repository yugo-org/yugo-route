package com.yugo.route.controller;

import com.yugo.route.dto.response.FareCalculation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.yugo.route.service.FareService;

import java.util.UUID;

@RestController
@RequestMapping("/api/fares")
@RequiredArgsConstructor
@Tag(
        name = "Fares",
        description = "APIs for calculating fares between stops on a route"
)
public class FareController {
    private final FareService fareService;

    @GetMapping("/calculate")
    @Operation(
            summary = "Calculate fare",
            description = "Calculates the fare for a trip between two stops on a specific route."
    )
    public FareCalculation calculateFare(
            @RequestParam
            @Parameter(name = "routeId", description = "UUID of the route") UUID routeId,
            @RequestParam
            @Parameter(name = "fromStopId", description = "UUID of the starting stop") UUID fromStopId,
            @RequestParam
            @Parameter(name = "toStopId", description = "UUID of the destination stop") UUID toStopId) {

        return fareService.calculateFare(routeId, fromStopId, toStopId);
    }


}

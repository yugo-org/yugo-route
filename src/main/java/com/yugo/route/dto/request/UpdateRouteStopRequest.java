package com.yugo.route.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Schema(name = "UpdateRouteStopRequest", description = "Update a stop's position or distance on a route")
public class UpdateRouteStopRequest {

    @Positive
    @Schema(description = "New sequence position (1-based)", example = "3")
    private Integer sequence;

    @DecimalMin("0.0")
    @Schema(description = "Cumulative distance from first stop in km", example = "4.20")
    private Double distanceFromStart;
}

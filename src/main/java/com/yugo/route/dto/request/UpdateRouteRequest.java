package com.yugo.route.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(name = "UpdateRouteRequest", description = "Partial update for a route — all fields optional")
public class UpdateRouteRequest {

    @Schema(description = "Route display name", example = "Ratnapark - Kalanki (updated)")
    private String name;

    @Positive
    @Schema(description = "Base fare in NPR", example = "20.00")
    private BigDecimal baseFare;

    @Pattern(regexp = "^(FLAT|DISTANCE)$", message = "fareMode must be FLAT or DISTANCE")
    @Schema(description = "Fare calculation mode: FLAT or DISTANCE", example = "DISTANCE")
    private String fareMode;

    @Positive
    @Schema(description = "Fixed fare (NPR) — required when fareMode=FLAT", example = "25.00")
    private BigDecimal flatFare;

    @Positive
    @Schema(description = "Per-km rate (NPR) — used when fareMode=DISTANCE", example = "2.50")
    private BigDecimal farePerKm;

    @Schema(description = "Activate or deactivate route", example = "true")
    private Boolean isActive;

    @Schema(description = "Route path as ordered list of [longitude, latitude] coordinate pairs",
            example = "[[85.3155,27.7033],[85.3148,27.7124],[85.2788,27.6943]]")
    private List<List<Double>> path;
}

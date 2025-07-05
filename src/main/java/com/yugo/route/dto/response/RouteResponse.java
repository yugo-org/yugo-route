package com.yugo.route.dto.response;

import com.yugo.route.model.Route;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;


@Data
@AllArgsConstructor
@Schema(
        name = "RouteResponse",
        description = "Response object containing route details")
public class RouteResponse {
    @Schema(
            description = "Unique identifier for the route",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    private UUID routeId;

    @Schema(
            description = "Unique route code (e.g. R01)",
            example = "R01"
    )
    private String code;

    @Schema(
            description = "Human-readable name for the route",
            example = "City Center to Airport"
    )
    private String name;

    @Schema(
            description = "Base fare for the route in Nepalese Rupees",
            example = "15.00"
    )
    private BigDecimal baseFare;

    public static RouteResponse fromEntity(Route route) {
        return new RouteResponse(
                route.getRouteId(),
                route.getCode(),
                route.getName(),
                route.getBaseFare()
        );
    }
}
package com.yugo.route.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(
        name = "CreateRouteRequest",
        description = "Request object for creating a new route")
public class CreateRouteRequest {
    @NotBlank
    @Pattern(regexp = "^R\\d{2}$")
    @Schema(
            description = "Unique route code",
            example = "R01",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @NotBlank
    @Schema(
            description = "Human-readable name for the route",
            example = "Ratnapark-Koteshwor",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String name;

    @NotNull
    @Positive
    @Schema(
            description = "Base fare for the route in Nepalese Rupees",
            example = "20.00",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private BigDecimal baseFare;
}
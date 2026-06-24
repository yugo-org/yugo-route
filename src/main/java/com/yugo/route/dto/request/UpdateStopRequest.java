package com.yugo.route.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Schema(name = "UpdateStopRequest", description = "Partial update for a stop — all fields optional")
public class UpdateStopRequest {

    @Schema(description = "Stop display name", example = "Ratnapark Main Stand")
    private String name;

    @Schema(description = "Nearby landmark hint", example = "Near clock tower")
    private String landmark;

    @DecimalMin("-90.0") @DecimalMax("90.0")
    @Schema(description = "Latitude in decimal degrees", example = "27.7033")
    private Double latitude;

    @DecimalMin("-180.0") @DecimalMax("180.0")
    @Schema(description = "Longitude in decimal degrees", example = "85.3155")
    private Double longitude;

    @Positive
    @Schema(description = "NFC/GPS detection radius in metres", example = "80")
    private Integer detectionRadius;

    @Pattern(regexp = "^(REGULAR|MAJOR|TERMINAL)$", message = "stopClass must be REGULAR, MAJOR or TERMINAL")
    @Schema(description = "Stop classification: REGULAR, MAJOR or TERMINAL", example = "MAJOR")
    private String stopClass;
}

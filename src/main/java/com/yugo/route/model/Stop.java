package com.yugo.route.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.locationtech.jts.geom.Point;
import java.util.UUID;

@Entity
@Table(name = "stops")
@Data
@Schema(name = "Stop", description = "Physical bus stop")
public class Stop {
    @Id
    @GeneratedValue
    @Schema(description = "Unique identifier for the stop", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID stopId;

    @Column(unique = true)
    @Pattern(regexp = "^STP\\d{3}$")
    @Schema(description = "Unique stop code", requiredMode = Schema.RequiredMode.REQUIRED, example = "STP001")
    private String code;

    @NotBlank
    @Schema(description = "Human-readable name", requiredMode = Schema.RequiredMode.REQUIRED, example = "Ratnapark")
    private String name;

    @Column(columnDefinition = "geography(Point,4326)")
    @Schema(description = "WGS84 coordinates", requiredMode = Schema.RequiredMode.REQUIRED)
    private Point location;

    @Positive
    @Schema(description = "Detection radius in meters", example = "100")
    private Integer detectionRadius = 100;

    @Schema(description = "Landmark hint", example = "Near Clock Tower")
    private String landmark;
}
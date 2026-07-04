package com.yugo.route.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.LineString;
import org.springframework.data.annotation.CreatedDate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "routes")
@Data
@NoArgsConstructor
@AllArgsConstructor

@Schema(name = "Route", description = "Transport route entity")
public class Route {
    @Id
    @GeneratedValue
    @Schema(
            description = "Unique identifier for the route",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    private UUID routeId;

    @Column(unique = true)
    @Pattern(regexp = "^R\\d{2}$")
    @Schema(
            description = "Route code (e.g. R01)",
            requiredMode = Schema.RequiredMode.REQUIRED,
            example = "R01"
    )
    private String code;

    @NotBlank
    @Schema(
            description = "Human-readable route name",
            requiredMode = Schema.RequiredMode.REQUIRED,
            example = "City Center to Airport"
    )
    private String name;

    @Positive
    @Schema(
            description = "Base fare for the route in Nepalese Rupees",
            requiredMode = Schema.RequiredMode.REQUIRED,
            example = "150.00"
    )
    private BigDecimal baseFare;

    @Schema(
            description = "Indicates if the route is currently active",
            defaultValue = "true",
            example = "true"
    )
    private Boolean isActive = true;

    @Column(name = "fare_per_km", precision = 8, scale = 2)
    private BigDecimal farePerKm = BigDecimal.valueOf(2.50);

    @Column(name = "fare_mode", length = 10)
    private String fareMode = "DISTANCE";

    @Column(name = "flat_fare", precision = 8, scale = 2)
    private BigDecimal flatFare;

    @Column(columnDefinition = "geometry(LineString,4326)")
    @Schema(description = "Route polyline as PostGIS LineString — use ST_AsGeoJSON to retrieve as GeoJSON")
    private LineString path;

    @Column(name = "operator_name")
    private String operatorName;

    @CreatedDate
    private Instant createdAt;
}
package com.yugo.route.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.locationtech.jts.geom.Point;
import java.util.UUID;

import static org.geolatte.geom.GeometryType.*;

@Entity
@Table(name = "stops")
@Data @Getter @Setter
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

    @Column(columnDefinition = "geometry(Point,4326)", nullable = false)
//    @Convert(converter = PointConverter.class)
    private Point location;


    @Positive
    @Schema(description = "Detection radius in meters", example = "100")
    private Integer detectionRadius = 100;

    @Schema(description = "Landmark hint", example = "Near Clock Tower")
    private String landmark;

    @Column(name = "stop_class", length = 10)
    @Schema(description = "Stop classification: REGULAR, MAJOR, TERMINAL", example = "REGULAR")
    private String stopClass = "REGULAR";
}
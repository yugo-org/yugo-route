package com.yugo.route.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Entity
@Getter @Setter
@Table(name = "route_stops")
@IdClass(RouteStop.RouteStopId.class)
@Schema(
        name = "RouteStop",
        description = "Represents a stop on a specific route with its sequence and distance from start")
public class RouteStop {
    @Id
    @ManyToOne
    @JoinColumn(name = "route_id")
    @Schema(
            description = "Unique identifier for the route this stop belongs to",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    private Route route;

    @Id
    @ManyToOne
    @JoinColumn(name = "stop_id")
    @Schema(
            description = "Unique identifier for the stop on this route",
            example = "550e8400-e29b-41d4-a716-446655440001"
    )
    private Stop stop;

    @Schema(
            description = "Sequence number of the stop on the route, indicating its order",
            example = "1"
    )
    private Integer sequence;

    @Column(name = "distance_from_start", precision = 8, scale = 2)
    @Schema(
            description = "Distance of the stop from the start of the route in kilometers",
            example = "2.5"
    )
    private BigDecimal distanceFromStart;

    @Data
    public static class RouteStopId implements Serializable {
        private UUID route;
        private UUID stop;
    }
}
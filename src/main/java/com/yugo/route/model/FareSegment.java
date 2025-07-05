package com.yugo.route.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "fare_segments")
@Data
@Schema(
        name = "FareSegment",
        description = "Represents a fare segment between two stops on a route"
)
public class FareSegment {
    @EmbeddedId
    private FareSegmentId id;

    @Positive
    @Schema(
            description = "Fare amount for this segment in Nepalese Rupees",
            requiredMode = Schema.RequiredMode.REQUIRED,
            example = "15.00"
    )

    private BigDecimal fare;

    @ManyToOne
    @MapsId("routeId")
    @JoinColumn(name = "route_id")
    @Schema(
            description = "Unique identifier for the route this fare segment belongs to",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    private Route route;

    @ManyToOne
    @MapsId("fromStopId")
    @JoinColumn(name = "from_stop_id")
    @Schema(
            description = "Unique identifier for the starting stop of this fare segment",
            example = "550e8400-e29b-41d4-a716-446655440001"
    )
    private Stop fromStop;

    @ManyToOne
    @MapsId("toStopId")
    @JoinColumn(name = "to_stop_id")
    @Schema(
            description = "Unique identifier for the ending stop of this fare segment",
            example = "550e8400-e29b-41d4-a716-446655440002"
    )
    private Stop toStop;


    @Data
    @Embeddable
    public static class FareSegmentId implements Serializable {
        private UUID routeId;
        private UUID fromStopId;
        private UUID toStopId;
    }
}

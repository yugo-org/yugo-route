package com.yugo.route.dto.response;


import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class RouteStopResponse {
    private UUID routeId;
    private UUID stopId;
    private Integer sequence;
    private BigDecimal distanceFromStart;
}

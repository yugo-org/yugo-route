package com.yugo.route.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class RouteStopDetailResponse {
    private UUID routeId;
    private String routeCode;
    private UUID stopId;
    private String stopName;
    private double lat;
    private double lon;
    private int sequence;
    private double distanceFromPrevKm;
}

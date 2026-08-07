package com.yugo.route.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NearbyRouteDTO {
    private UUID routeId;
    private String code;
    private String name;
    private Double distanceMeters;
}

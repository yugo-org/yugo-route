package com.yugo.route.mapper;

import com.yugo.common.dto.route.RouteResponse;
import com.yugo.route.model.Route;

public class RouteMapper {
    public static RouteResponse fromEntity(Route route) {
        return RouteResponse.builder()
                .routeId(route.getRouteId())
                .code(route.getCode())
                .name(route.getName())
                .baseFare(route.getBaseFare())
                .build();
    }
}
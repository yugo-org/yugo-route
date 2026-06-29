package com.yugo.route.mapper;

import com.yugo.common.dto.route.RouteResponse;
import com.yugo.route.dto.response.RouteSummaryResponse;
import com.yugo.route.model.Route;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.LineString;

public class RouteMapper {

    public static RouteResponse fromEntity(Route route) {
        return RouteResponse.builder()
                .routeId(route.getRouteId())
                .code(route.getCode())
                .name(route.getName())
                .baseFare(route.getBaseFare())
                .fareMode(route.getFareMode())
                .flatFare(route.getFlatFare())
                .farePerKm(route.getFarePerKm())
                .path(toGeoJson(route.getPath()))
                .build();
    }

    public static RouteSummaryResponse toSummary(Route route) {
        return RouteSummaryResponse.builder()
                .routeId(route.getRouteId())
                .code(route.getCode())
                .name(route.getName())
                .stopCount(0)
                .active(route.getIsActive())
                .build();
    }

    private static String toGeoJson(LineString ls) {
        if (ls == null) return null;
        StringBuilder sb = new StringBuilder("{\"type\":\"LineString\",\"coordinates\":[");
        Coordinate[] coords = ls.getCoordinates();
        for (int i = 0; i < coords.length; i++) {
            if (i > 0) sb.append(',');
            // PostGIS stores as (x=lon, y=lat)
            sb.append('[').append(coords[i].x).append(',').append(coords[i].y).append(']');
        }
        sb.append("]}");
        return sb.toString();
    }
}

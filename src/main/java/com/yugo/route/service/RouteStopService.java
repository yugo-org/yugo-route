package com.yugo.route.service;

import com.yugo.common.dto.route.AddStopToRouteRequest;
import com.yugo.common.dto.route.RouteStopResponse;
import com.yugo.route.dto.request.UpdateRouteStopRequest;
import com.yugo.route.exception.ResourceNotFoundException;
import com.yugo.route.model.*;
import com.yugo.route.repository.*;
import jakarta.validation.ValidationException;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RouteStopService {
    private final RouteStopRepository routeStopRepository;
    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;
    private final NamedParameterJdbcTemplate jdbc;

    private static final GeometryFactory GF = new GeometryFactory(new PrecisionModel(), 4326);

    @Transactional
    public RouteStopResponse addStopToRoute(UUID routeId, AddStopToRouteRequest request) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResourceNotFoundException("Route not found"));

        Stop stop;
        if (request.getStopId() != null) {
            stop = stopRepository.findById(request.getStopId())
                    .orElseThrow(() -> new ResourceNotFoundException("Stop not found: " + request.getStopId()));
        } else {
            if (request.getName() == null || request.getLatitude() == null || request.getLongitude() == null) {
                throw new ValidationException("name, latitude and longitude required when stopId not provided");
            }
            stop = new Stop();
            stop.setStopId(UUID.randomUUID());
            stop.setName(request.getName());
            stop.setCode(request.getCode());
            stop.setLandmark(request.getLandmark());
            stop.setStopClass(request.getStopClass() != null ? request.getStopClass() : "REGULAR");
            stop.setDetectionRadius(request.getDetectionRadius() != null ? request.getDetectionRadius() : 50);
            Point point = GF.createPoint(new org.locationtech.jts.geom.Coordinate(request.getLongitude(), request.getLatitude()));
            stop.setLocation(point);
            stop = stopRepository.save(stop);
        }

        double distanceFromStart = resolveDistance(request, route, stop);

        RouteStop routeStop = new RouteStop();
        routeStop.setRoute(route);
        routeStop.setStop(stop);
        routeStop.setSequence(request.getSequence());
        routeStop.setDistanceFromStart(BigDecimal.valueOf(distanceFromStart));
        routeStop = routeStopRepository.save(routeStop);

        return mapToResponse(routeStop);
    }

    public List<RouteStopResponse> getRouteStops(UUID routeId) {
        if (!routeRepository.existsById(routeId)) {
            throw new ResourceNotFoundException("Route not found");
        }
        return routeStopRepository.findByRouteIdOrderBySequence(routeId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void removeStopFromRoute(UUID routeId, UUID stopId) {
        RouteStop routeStop = routeStopRepository.findByRouteIdAndStopId(routeId, stopId)
                .orElseThrow(() -> new ResourceNotFoundException("Stop not found in the specified route"));
        routeStopRepository.delete(routeStop);
    }

    @Transactional
    public RouteStopResponse updateRouteStop(UUID routeId, UUID stopId, UpdateRouteStopRequest req) {
        RouteStop rs = routeStopRepository.findByRouteIdAndStopId(routeId, stopId)
                .orElseThrow(() -> new ResourceNotFoundException("Stop " + stopId + " not on route " + routeId));

        if (req.getSequence() != null) {
            boolean seqTaken = routeStopRepository.existsByRouteIdAndSequenceAndStopNot(routeId, req.getSequence(), stopId);
            if (seqTaken) throw new ValidationException("Sequence " + req.getSequence() + " already used by another stop on this route");
            rs.setSequence(req.getSequence());
        }
        if (req.getDistanceFromStart() != null) {
            rs.setDistanceFromStart(BigDecimal.valueOf(req.getDistanceFromStart()));
        }

        rs = routeStopRepository.save(rs);
        return mapToResponse(rs);
    }

    private double resolveDistance(AddStopToRouteRequest req, Route route, Stop stop) {
        if (req.getDistanceFromStart() != null) return req.getDistanceFromStart();
        if (route.getPath() != null && stop.getLocation() != null) {
            try {
                String sql = """
                    SELECT ST_Length(
                        ST_LineSubstring(
                            ST_GeomFromWKB(:path, 4326),
                            0,
                            ST_LineLocatePoint(ST_GeomFromWKB(:path, 4326), ST_GeomFromWKB(:point, 4326))
                        )::geography
                    ) / 1000.0
                    """;
                org.locationtech.jts.io.WKBWriter writer = new org.locationtech.jts.io.WKBWriter();
                MapSqlParameterSource params = new MapSqlParameterSource()
                        .addValue("path", writer.write(route.getPath()))
                        .addValue("point", writer.write(stop.getLocation()));
                Double dist = jdbc.queryForObject(sql, params, Double.class);
                return dist != null ? dist : 0.0;
            } catch (Exception ignored) {}
        }
        return 0.0;
    }

    private RouteStopResponse mapToResponse(RouteStop rs) {
        Stop stop = rs.getStop();
        Route route = rs.getRoute();
        return RouteStopResponse.builder()
                .routeId(route.getRouteId())
                .routeCode(route.getCode())
                .operatorName(route.getOperatorName())
                .stopId(stop.getStopId())
                .stopCode(stop.getCode())
                .stopName(stop.getName())
                .latitude(stop.getLocation() != null ? stop.getLocation().getY() : null)
                .longitude(stop.getLocation() != null ? stop.getLocation().getX() : null)
                .sequence(rs.getSequence())
                .distanceFromStart(rs.getDistanceFromStart() != null ? rs.getDistanceFromStart().doubleValue() : null)
                .build();
    }

    public List<RouteStopResponse> getAllRouteStops() {
        return routeStopRepository.findAllWithRouteAndStop().stream()
                .map(this::mapToResponse)
                .toList();
    }
}

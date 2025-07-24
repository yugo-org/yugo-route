package com.yugo.route.service;

import com.yugo.route.dto.response.StopResponseInternal;
import com.yugo.route.model.Stop;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.WKBReader;
import org.springframework.jdbc.core.RowMapper;

import java.sql.SQLException;

@Service
@RequiredArgsConstructor
public class StopService {
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    // RowMapper for Stop entity
    private static final RowMapper<Stop> stopRowMapper = (rs, rowNum) -> {
        Stop stop = new Stop();
        stop.setStopId(UUID.fromString(rs.getString("stop_id")));
        stop.setCode(rs.getString("code"));
        stop.setName(rs.getString("name"));
        stop.setLandmark(rs.getString("landmark"));
        stop.setDetectionRadius(rs.getInt("detection_radius"));

        byte[] locationBytes = rs.getBytes("location");
        if (locationBytes != null) {
            try {
                WKBReader reader = new WKBReader();
                Geometry geometry = reader.read(locationBytes);
                if (geometry instanceof Point point) {
                    stop.setLocation(point);
                }
            } catch (Exception e) {
                throw new SQLException("Failed to parse geometry", e);
            }
        }
        return stop;
    };

    // RowMapper for StopResponseInternal DTO
    private static final RowMapper<StopResponseInternal> stopResponseRowMapper = (rs, rowNum) -> {
        StopResponseInternal stop = new StopResponseInternal();
        stop.setStopId(UUID.fromString(rs.getString("stop_id")));
        stop.setCode(rs.getString("code"));
        stop.setName(rs.getString("name"));
        stop.setLandmark(rs.getString("landmark"));

        byte[] locationBytes = rs.getBytes("location");
        if (locationBytes != null) {
            try {
                WKBReader reader = new WKBReader();
                Geometry geometry = reader.read(locationBytes);
                if (geometry instanceof Point point) {
                    stop.setLatitude(point.getY()); // latitude
                    stop.setLongitude(point.getX()); // longitude
                }
            } catch (Exception e) {
                throw new SQLException("Failed to parse geometry", e);
            }
        }
        return stop;
    };

    public Optional<Stop> findNearestStop(double lat, double lon, UUID routeId) {
        String baseSql = """
            SELECT s.stop_id, s.code, s.name, s.landmark, s.detection_radius, ST_AsBinary(s.location) AS location
            FROM stops s
            """;

        String whereClause = "";
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("lat", lat)
                .addValue("lon", lon);

        if (routeId != null) {
            whereClause = """
                WHERE EXISTS (
                    SELECT 1 FROM route_stops rs
                    WHERE rs.stop_id = s.stop_id AND rs.route_id = :routeId
                )
                """;
            params.addValue("routeId", routeId);
        }

        String orderLimitClause = """
            ORDER BY ST_Distance(
                s.location,
                ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)
            )
            LIMIT 1
            """;

        String sql = baseSql + whereClause + orderLimitClause;

        try {
            Stop stop = namedParameterJdbcTemplate.queryForObject(sql, params, stopRowMapper);
            return Optional.ofNullable(stop);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<StopResponseInternal> getAllStops() {
        String sql = "SELECT stop_id, code, name, landmark, ST_AsBinary(location) as location FROM stops";
        return namedParameterJdbcTemplate.query(sql, stopResponseRowMapper);
    }

    public StopResponseInternal createStop(StopResponseInternal stopRequest) {
        String sql = "INSERT INTO stops (stop_id, code, name, landmark, location) " +
                "VALUES (:stopId, :code, :name, :landmark, ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)) " +
                "RETURNING stop_id, code, name, landmark, ST_AsBinary(location) as location";

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("stopId", stopRequest.getStopId())
                .addValue("code", stopRequest.getCode())
                .addValue("name", stopRequest.getName())
                .addValue("landmark", stopRequest.getLandmark())
                .addValue("lon", stopRequest.getLongitude())
                .addValue("lat", stopRequest.getLatitude());

        return namedParameterJdbcTemplate.queryForObject(sql, params, stopResponseRowMapper);
    }
}
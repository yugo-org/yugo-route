package com.yugo.route.service;

import com.yugo.route.dto.response.StopResponse;
import com.yugo.route.model.Stop;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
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

import java.sql.ResultSet;
import java.sql.SQLException;

@Service
@RequiredArgsConstructor
public class StopService {
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate; // Use this instead of JdbcTemplate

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



    public List<StopResponse> getAllStops() {
        String sql = "SELECT * FROM stops";
        return namedParameterJdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(StopResponse.class)
        );
    }
    private static final RowMapper<Stop> stopRowMapper = (rs, rowNum) -> {
        Stop stop = new Stop();
        stop.setStopId(UUID.fromString(rs.getString("stop_id")));
        stop.setCode(rs.getString("code"));
        stop.setName(rs.getString("name"));
        stop.setLandmark(rs.getString("landmark"));
        stop.setDetectionRadius((int) rs.getDouble("detection_radius"));

        // Read geometry using WKB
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
}

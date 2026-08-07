package com.yugo.route.repository.custom;

import com.yugo.route.dto.NearbyRouteDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CustomRouteRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    /** Active routes whose path passes closest to the point, nearest first. Distance in metres. */
    public List<NearbyRouteDTO> findNearbyRoutes(double lat, double lon, int limit) {
        String sql = """
            SELECT route_id AS "routeId", code, name,
                   ST_Distance(path::geography,
                               ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography) AS "distanceMeters"
            FROM routes
            WHERE path IS NOT NULL AND is_active = true
            ORDER BY "distanceMeters" ASC
            LIMIT :limit
            """;
        return jdbcTemplate.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("lat", lat)
                        .addValue("lon", lon)
                        .addValue("limit", limit),
                new BeanPropertyRowMapper<>(NearbyRouteDTO.class));
    }
}

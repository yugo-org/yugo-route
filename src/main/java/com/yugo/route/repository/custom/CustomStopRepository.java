package com.yugo.route.repository.custom;

import com.yugo.route.model.Stop;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate; // Changed from JdbcTemplate
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CustomStopRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate; // Use this instead

    public Stop findNearestStopNative(double lat, double lon) {
        String sql = "SELECT * FROM stops ORDER BY ST_Distance(location, ST_MakePoint(:lon, :lat)) LIMIT 1";
        return jdbcTemplate.queryForObject(
                sql,
                new MapSqlParameterSource()
                        .addValue("lat", lat)
                        .addValue("lon", lon),
                new BeanPropertyRowMapper<>(Stop.class)
        );
    }
}
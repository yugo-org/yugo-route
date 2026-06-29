package com.yugo.route.service;

import com.yugo.common.dto.route.StopDTO;
import com.yugo.route.dto.request.UpdateStopRequest;
import com.yugo.route.dto.request.filter.StopFilterRequest;
import com.yugo.route.exception.ResourceNotFoundException;
import com.yugo.route.model.Stop;
import com.yugo.route.repository.RouteStopRepository;
import com.yugo.route.repository.StopRepository;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;

import java.util.*;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.WKBReader;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.util.StringUtils;

import java.sql.SQLException;
import java.util.stream.Collectors;

import static org.hibernate.spatial.SpatialFunction.filter;

@Service
@RequiredArgsConstructor
public class StopService {
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final StopRepository stopRepository;
    private final RouteStopRepository routeStopRepository;

    private static final Map<String, String> SORTABLE_COLUMNS = Map.of(
            "code", "code",
            "name", "name",
            "stopClass", "stop_class",
            "detectionRadius", "detection_radius"
    );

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

    private static final RowMapper<StopDTO> stopDtoRowMapper = (rs, rowNum) -> {
        StopDTO stop = new StopDTO();
        stop.setStopId(UUID.fromString(rs.getString("stop_id")));
        stop.setCode(rs.getString("code"));
        stop.setName(rs.getString("name"));
        stop.setLandmark(rs.getString("landmark"));

        String stopClass = null;
        try { stopClass = rs.getString("stop_class"); } catch (Exception ignored) {}
        // StopDTO doesn't have stopClass yet — include as extra field if needed

        byte[] locationBytes = rs.getBytes("location");
        if (locationBytes != null) {
            try {
                WKBReader reader = new WKBReader();
                Geometry geometry = reader.read(locationBytes);
                if (geometry instanceof Point point) {
                    stop.setLatitude(point.getY());
                    stop.setLongitude(point.getX());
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

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("lat", lat)
                .addValue("lon", lon);

        String whereClause = "";
        if (routeId != null) {
            whereClause = """
                WHERE EXISTS (
                    SELECT 1 FROM route_stops rs
                    WHERE rs.stop_id = s.stop_id AND rs.route_id = :routeId
                )
                """;
            params.addValue("routeId", routeId);
        }

        String sql = baseSql + whereClause + """
            ORDER BY ST_Distance(s.location, ST_SetSRID(ST_MakePoint(:lon, :lat), 4326))
            LIMIT 1
            """;

        try {
            return Optional.ofNullable(namedParameterJdbcTemplate.queryForObject(sql, params, stopRowMapper));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Page<StopDTO> getAllStops(Pageable pageable, StopFilterRequest filter) {

        // 1. Build WHERE clauses dynamically
        List<String> conditions = new ArrayList<>();
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (StringUtils.hasText(filter.getName())) {
            conditions.add("LOWER(name) LIKE LOWER(:name)");
            params.addValue("name", "%" + filter.getName() + "%");
        }
        if (StringUtils.hasText(filter.getCode())) {
            conditions.add("LOWER(code) LIKE LOWER(:code)");
            params.addValue("code", "%" + filter.getCode() + "%");
        }
        if (StringUtils.hasText(filter.getStopClass())) {
            conditions.add("stop_class = :stopClass");
            params.addValue("stopClass", filter.getStopClass());
        }

        String whereClause = conditions.isEmpty()
                ? ""
                : "WHERE " + String.join(" AND ", conditions);

        // 2. COUNT query — same WHERE, no LIMIT/OFFSET
        String countSql = "SELECT COUNT(*) FROM stops " + whereClause;
        Long total = namedParameterJdbcTemplate.queryForObject(countSql, params, Long.class);
        if (total == null) total = 0L;

        // 3. Resolve ORDER BY from Pageable safely (whitelist to avoid SQL injection)
        String orderBy = resolveOrderBy(pageable.getSort());

        // 4. Data query — with LIMIT/OFFSET
        String dataSql = """
            SELECT stop_id, code, name, landmark, stop_class,
                   ST_AsBinary(location) as location
            FROM stops
            """ + whereClause + """
             ORDER BY """ + orderBy + """
             LIMIT :limit OFFSET :offset
            """;

        params.addValue("limit", pageable.getPageSize());
        params.addValue("offset", pageable.getOffset());   // page * size

        List<StopDTO> content = namedParameterJdbcTemplate.query(dataSql, params, stopDtoRowMapper);

        // 5. Wrap into Page
        return new PageImpl<>(content, pageable, total);
    }

    public StopDTO getById(UUID stopId) {
        String sql = """
            SELECT stop_id, code, name, landmark, stop_class, ST_AsBinary(location) as location
            FROM stops WHERE stop_id = :stopId
            """;
        try {
            return namedParameterJdbcTemplate.queryForObject(sql,
                    new MapSqlParameterSource("stopId", stopId), stopDtoRowMapper);
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException("Stop not found: " + stopId);
        }
    }

    public StopDTO createStop(StopDTO stopRequest) {
        String sql = """
            INSERT INTO stops (stop_id, code, name, landmark, location, stop_class)
            VALUES (:stopId, :code, :name, :landmark, ST_SetSRID(ST_MakePoint(:lon, :lat), 4326), :stopClass)
            RETURNING stop_id, code, name, landmark, stop_class, ST_AsBinary(location) as location
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("stopId", stopRequest.getStopId() != null ? stopRequest.getStopId() : UUID.randomUUID())
                .addValue("code", stopRequest.getCode())
                .addValue("name", stopRequest.getName())
                .addValue("landmark", stopRequest.getLandmark())
                .addValue("lon", stopRequest.getLongitude())
                .addValue("lat", stopRequest.getLatitude())
                .addValue("stopClass", "REGULAR");

        return namedParameterJdbcTemplate.queryForObject(sql, params, stopDtoRowMapper);
    }

    @Transactional
    public StopDTO updateStop(UUID stopId, UpdateStopRequest req) {
        // Verify exists
        if (!stopRepository.existsById(stopId)) {
            throw new ResourceNotFoundException("Stop not found: " + stopId);
        }

        List<String> setClauses = new ArrayList<>();
        MapSqlParameterSource params = new MapSqlParameterSource("stopId", stopId);

        if (req.getName() != null) {
            setClauses.add("name = :name");
            params.addValue("name", req.getName());
        }
        if (req.getLandmark() != null) {
            setClauses.add("landmark = :landmark");
            params.addValue("landmark", req.getLandmark());
        }
        if (req.getLatitude() != null && req.getLongitude() != null) {
            setClauses.add("location = ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)");
            params.addValue("lat", req.getLatitude());
            params.addValue("lon", req.getLongitude());
        } else if (req.getLatitude() != null || req.getLongitude() != null) {
            throw new ValidationException("Both latitude and longitude must be provided together");
        }
        if (req.getDetectionRadius() != null) {
            setClauses.add("detection_radius = :detectionRadius");
            params.addValue("detectionRadius", req.getDetectionRadius());
        }
        if (req.getStopClass() != null) {
            setClauses.add("stop_class = :stopClass");
            params.addValue("stopClass", req.getStopClass());
        }

        if (setClauses.isEmpty()) {
            return getById(stopId);
        }

        String sql = "UPDATE stops SET " + String.join(", ", setClauses) +
                " WHERE stop_id = :stopId " +
                "RETURNING stop_id, code, name, landmark, stop_class, ST_AsBinary(location) as location";

        return namedParameterJdbcTemplate.queryForObject(sql, params, stopDtoRowMapper);
    }

    @Transactional
    public void deleteStop(UUID stopId) {
        if (!stopRepository.existsById(stopId)) {
            throw new ResourceNotFoundException("Stop not found: " + stopId);
        }
        if (!routeStopRepository.findByStopId(stopId).isEmpty()) {
            throw new ValidationException("Cannot delete stop — it belongs to one or more routes. Remove it from routes first.");
        }
        stopRepository.deleteById(stopId);
    }


    private String resolveOrderBy(Sort sort) {
        if (sort.isUnsorted()) {
            return "code ASC"; // default
        }

        return sort.stream()
                .map(order -> {
                    String column = SORTABLE_COLUMNS.get(order.getProperty());
                    if (column == null) {
                        throw new IllegalArgumentException("Cannot sort by field: " + order.getProperty());
                    }
                    return column + " " + (order.isAscending() ? "ASC" : "DESC");
                })
                .collect(Collectors.joining(", "));
    }


}

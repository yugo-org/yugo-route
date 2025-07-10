package com.yugo.route.service;

import com.yugo.route.dto.ImportResult;
import com.yugo.route.model.Stop;
import com.yugo.route.repository.StopRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Coordinate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImportService {

    private final StopRepository stopRepository;
    private final GeometryFactory geometryFactory = new GeometryFactory();

    @Transactional
    public ImportResult importStopsFromCsv(String csvData) {
        String[] lines = csvData.split("\n");

        // Skip header
        int startIdx = (lines[0].toLowerCase().contains("stopcode")) ? 1 : 0;
        int successCount = 0;
        int errorCount = 0;

        for (String line : lines) {
            try {
                String[] parts = line.split(",");
                if (parts.length < 5) {
                    errorCount++;
                    continue;
                }

                String code = parts[0].trim();
                String name = parts[1].trim();
                String landmark = parts[2].trim();
                double lat = Double.parseDouble(parts[3].trim());
                double lon = Double.parseDouble(parts[4].trim());

                Point location = geometryFactory.createPoint(new Coordinate(lon, lat));
                location.setSRID(4326);

                Stop stop = new Stop();
                stop.setCode(code);
                stop.setName(name);
                stop.setLandmark(landmark);
                stop.setLocation(location);
                stop.setDetectionRadius(100); // default

                stopRepository.save(stop);
                successCount++;
            } catch (Exception e) {
                errorCount++;
                log.error("Failed to import line: {}", line, e);
            }
        }

        return new ImportResult(successCount, errorCount);
    }
}

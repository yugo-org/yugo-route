package com.yugo.route.controller;


import com.yugo.route.dto.ImportResult;
import com.yugo.route.service.ImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/import")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(
        name = "Data Import",
        description = "APIs for bulk importing data such as stops from CSV files"
)
public class ImportController {
    private final ImportService importService;

    @PostMapping("/stops")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Import Stops from CSV",
            description = "Imports bus stops from a CSV file. The CSV should contain stop details like name, latitude, longitude, etc."
    )
    public ImportResult importStops(@RequestBody String csvData) {
        return importService.importStopsFromCsv(csvData);
    }
}

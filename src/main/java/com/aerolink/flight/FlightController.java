package com.aerolink.flight;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flights")
@CrossOrigin(origins = "*")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    public ResponseEntity<?> search(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String date
    ) {
        if (source.isBlank() || destination.isBlank() || date.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Source, destination and date are required."));
        }

        List<FlightRow> rows = flightService.search(source.trim(), destination.trim(), date.trim());
        return ResponseEntity.ok(rows);
    }
}

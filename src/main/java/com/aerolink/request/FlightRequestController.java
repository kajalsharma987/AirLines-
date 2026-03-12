package com.aerolink.request;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/flight-requests")
@CrossOrigin(origins = "*")
public class FlightRequestController {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final FlightRequestService flightRequestService;

    public FlightRequestController(FlightRequestService flightRequestService) {
        this.flightRequestService = flightRequestService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(@RequestBody FlightRequestCreateRequest request) {
        if (request == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid request body."));
        }

        request.setSource(clean(request.getSource()));
        request.setDestination(clean(request.getDestination()));
        request.setTravelDate(clean(request.getTravelDate()));
        request.setRequestedByName(clean(request.getRequestedByName()));
        request.setRequestedByEmail(clean(request.getRequestedByEmail()));

        if (isBlank(request.getSource()) || isBlank(request.getDestination()) || isBlank(request.getTravelDate())
                || isBlank(request.getRequestedByName()) || isBlank(request.getRequestedByEmail())) {
            return ResponseEntity.badRequest().body(Map.of("message", "All request fields are required."));
        }
        if (!EMAIL_PATTERN.matcher(request.getRequestedByEmail()).matches()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid email format."));
        }

        flightRequestService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Flight request sent to admin."));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }
}

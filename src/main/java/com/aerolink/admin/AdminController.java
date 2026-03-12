package com.aerolink.admin;

import com.aerolink.booking.BookingRow;
import com.aerolink.booking.BookingService;
import com.aerolink.contact.ContactMessageRow;
import com.aerolink.contact.ContactService;
import com.aerolink.flight.FlightCreateRequest;
import com.aerolink.flight.FlightRow;
import com.aerolink.flight.FlightService;
import com.aerolink.request.FlightRequestRow;
import com.aerolink.request.FlightRequestService;
import com.aerolink.user.UserAuthService;
import com.aerolink.user.UserProfile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminAuthService authService;
    private final ContactService contactService;
    private final BookingService bookingService;
    private final FlightService flightService;
    private final UserAuthService userAuthService;
    private final FlightRequestService flightRequestService;

    public AdminController(AdminAuthService authService, ContactService contactService, BookingService bookingService, FlightService flightService, UserAuthService userAuthService, FlightRequestService flightRequestService) {
        this.authService = authService;
        this.contactService = contactService;
        this.bookingService = bookingService;
        this.flightService = flightService;
        this.userAuthService = userAuthService;
        this.flightRequestService = flightRequestService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody AdminLoginRequest request) {
        String token = authService.login(request.getUsername(), request.getPassword());
        if (token == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid username or password."));
        }
        return ResponseEntity.ok(Map.of("token", token, "message", "Login successful."));
    }

    @GetMapping("/messages")
    public ResponseEntity<?> messages(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractToken(authorization);
        if (!authService.isTokenValid(token)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }

        List<ContactMessageRow> rows = contactService.findAll();
        return ResponseEntity.ok(rows);
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> bookings(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractToken(authorization);
        if (!authService.isTokenValid(token)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }

        List<BookingRow> rows = bookingService.findAll();
        return ResponseEntity.ok(rows);
    }

    @GetMapping("/flights")
    public ResponseEntity<?> flights(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractToken(authorization);
        if (!authService.isTokenValid(token)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }

        List<FlightRow> rows = flightService.findAll();
        return ResponseEntity.ok(rows);
    }

    @GetMapping("/stats")
    public ResponseEntity<?> stats(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractToken(authorization);
        if (!authService.isTokenValid(token)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }
        return ResponseEntity.ok(flightService.stats());
    }

    @GetMapping("/users")
    public ResponseEntity<?> users(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractToken(authorization);
        if (!authService.isTokenValid(token)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }
        List<UserProfile> rows = userAuthService.findAllProfiles();
        return ResponseEntity.ok(rows);
    }

    @GetMapping("/flight-requests")
    public ResponseEntity<?> flightRequests(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractToken(authorization);
        if (!authService.isTokenValid(token)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }
        List<FlightRequestRow> rows = flightRequestService.findPending();
        return ResponseEntity.ok(rows);
    }

    @PostMapping("/flights")
    public ResponseEntity<Map<String, String>> createFlight(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody FlightCreateRequest request
    ) {
        String token = extractToken(authorization);
        if (!authService.isTokenValid(token)) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }
        if (request == null
                || isBlank(request.getAirline())
                || isBlank(request.getSource())
                || isBlank(request.getDestination())
                || isBlank(request.getTravelDate())
                || isBlank(request.getTravelTime())
                || isBlank(request.getStatus())
                || request.getPrice() == null
                || request.getTotalSeats() == null
                || request.getPrice() <= 0
                || request.getTotalSeats() <= 0) {
            return ResponseEntity.badRequest().body(Map.of("message", "All flight fields are required."));
        }

        Long flightId = flightService.create(request);
        if (request.getRequestId() != null && flightId != null) {
            flightRequestService.markApproved(request.getRequestId(), flightId);
        }
        return ResponseEntity.ok(Map.of("message", request.getRequestId() == null ? "Flight created successfully." : "Flight created and request approved."));
    }

    private String extractToken(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            return null;
        }
        String prefix = "Bearer ";
        if (authorization.startsWith(prefix)) {
            return authorization.substring(prefix.length()).trim();
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

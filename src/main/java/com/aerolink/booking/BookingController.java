package com.aerolink.booking;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final BookingService bookingService;
    private final com.aerolink.user.UserAuthService userAuthService;

    public BookingController(BookingService bookingService, com.aerolink.user.UserAuthService userAuthService) {
        this.bookingService = bookingService;
        this.userAuthService = userAuthService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody BookingRequest request
    ) {
        if (request == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid request body."));
        }

        request.setPassengerName(clean(request.getPassengerName()));
        request.setPassengerEmail(clean(request.getPassengerEmail()));
        request.setPassengerPhone(clean(request.getPassengerPhone()));
        request.setSeatClass(clean(request.getSeatClass()));

        if (request.getFlightId() == null || isBlank(request.getPassengerName()) || isBlank(request.getPassengerEmail())
                || isBlank(request.getPassengerPhone()) || isBlank(request.getSeatClass())) {
            return ResponseEntity.badRequest().body(Map.of("message", "All booking fields are required."));
        }

        if (!EMAIL_PATTERN.matcher(request.getPassengerEmail()).matches()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid passenger email format."));
        }

        if (!PHONE_PATTERN.matcher(request.getPassengerPhone()).matches()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Phone must be 10 to 15 digits."));
        }

        try {
            bookingService.save(request, extractUserId(authorization));
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Booking saved successfully."));
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    private Long extractUserId(String authorization) {
        if (authorization == null || authorization.isBlank() || !authorization.startsWith("Bearer ")) {
            return null;
        }
        String token = authorization.substring("Bearer ".length()).trim();
        return userAuthService.getUserIdFromToken(token);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }
}

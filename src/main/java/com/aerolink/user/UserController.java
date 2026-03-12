package com.aerolink.user;

import com.aerolink.booking.BookingRow;
import com.aerolink.booking.BookingService;
import org.springframework.http.HttpStatus;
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
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final UserAuthService userAuthService;
    private final BookingService bookingService;

    public UserController(UserAuthService userAuthService, BookingService bookingService) {
        this.userAuthService = userAuthService;
        this.bookingService = bookingService;
    }

    @PostMapping("/signup")
    public ResponseEntity<Map<String, String>> signup(@RequestBody UserSignupRequest request) {
        if (request == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid request body."));
        }

        request.setName(clean(request.getName()));
        request.setEmail(clean(request.getEmail()));
        request.setPassword(clean(request.getPassword()));

        if (isBlank(request.getName()) || isBlank(request.getEmail()) || isBlank(request.getPassword())) {
            return ResponseEntity.badRequest().body(Map.of("message", "All signup fields are required."));
        }
        if (!EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid email format."));
        }
        if (request.getPassword().length() < 4) {
            return ResponseEntity.badRequest().body(Map.of("message", "Password must be at least 4 characters."));
        }

        try {
            userAuthService.signup(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Signup successful. Please login."));
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody UserLoginRequest request) {
        if (request == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid request body."));
        }

        request.setEmail(clean(request.getEmail()));
        request.setPassword(clean(request.getPassword()));
        String token = userAuthService.login(request);
        if (token == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid email or password."));
        }
        return ResponseEntity.ok(Map.of("token", token, "message", "Login successful."));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        Long userId = extractUserId(authorization);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }
        return ResponseEntity.ok(userAuthService.getProfile(userId));
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<?> myBookings(@RequestHeader(value = "Authorization", required = false) String authorization) {
        Long userId = extractUserId(authorization);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }
        List<BookingRow> rows = bookingService.findByUserId(userId);
        return ResponseEntity.ok(rows);
    }

    @GetMapping("/my-flight-requests")
    public ResponseEntity<?> myFlightRequests(@RequestHeader(value = "Authorization", required = false) String authorization) {
        Long userId = extractUserId(authorization);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized."));
        }
        UserProfile profile = userAuthService.getProfile(userId);
        if (profile == null || profile.getEmail() == null || profile.getEmail().isBlank()) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(bookingService.findFlightRequestsByEmail(profile.getEmail()));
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

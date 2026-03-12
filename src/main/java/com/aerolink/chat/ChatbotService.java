package com.aerolink.chat;

import com.aerolink.booking.BookingRow;
import com.aerolink.booking.BookingService;
import com.aerolink.request.FlightRequestRow;
import com.aerolink.request.FlightRequestService;
import com.aerolink.user.UserAuthService;
import com.aerolink.user.UserProfile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class ChatbotService {

    private final UserAuthService userAuthService;
    private final BookingService bookingService;
    private final FlightRequestService flightRequestService;

    public ChatbotService(UserAuthService userAuthService, BookingService bookingService, FlightRequestService flightRequestService) {
        this.userAuthService = userAuthService;
        this.bookingService = bookingService;
        this.flightRequestService = flightRequestService;
    }

    public String reply(String message, String authorization) {
        String normalized = message.toLowerCase(Locale.ROOT);
        Long userId = extractUserId(authorization);
        UserProfile profile = userId == null ? null : userAuthService.getProfile(userId);

        if (containsAny(normalized, "hello", "hi", "hey")) {
            return profile == null
                    ? "Welcome to AeroLink Concierge. I can assist with reservations, route requests, payments, account access, and general support."
                    : "Welcome back, " + profile.getName() + ". I can assist with your reservations, route requests, payments, and account support.";
        }

        if (containsAny(normalized, "thank", "thanks", "thank you", "ok", "okay", "great")) {
            return "You are welcome. If you need help with reservations, payments, route requests, or account access, I am here to assist.";
        }

        if (containsAny(normalized, "book", "booking", "my trip", "my booking", "itinerary")) {
            if (profile == null) {
                return "Please sign in first. Once signed in, I can review your booking status and guide you to your passenger dashboard.";
            }
            List<BookingRow> bookings = bookingService.findByUserId(userId);
            if (bookings.isEmpty()) {
                return "You do not have any confirmed reservations yet. Open Flight Search to find a route and continue to secure checkout.";
            }
            BookingRow latest = bookings.get(0);
            return "You currently have " + bookings.size() + " confirmed reservation(s). Your latest itinerary is "
                    + latest.getAirline() + " from " + latest.getSource() + " to " + latest.getDestination()
                    + " on " + latest.getTravelDate() + ".";
        }

        if (containsAny(normalized, "request", "route request", "flight request", "requested route")) {
            if (profile == null || profile.getEmail() == null || profile.getEmail().isBlank()) {
                return "You can submit a route request from the Flight Search page whenever no scheduled service is available.";
            }
            List<FlightRequestRow> requests = flightRequestService.findByRequestedEmail(profile.getEmail());
            if (requests.isEmpty()) {
                return "You do not have any active route requests at the moment. If a route is unavailable, use the request form on the Flight Search page.";
            }
            long approvedCount = requests.stream().filter(row -> "Approved".equalsIgnoreCase(row.getStatus())).count();
            FlightRequestRow latest = requests.get(0);
            return "You currently have " + requests.size() + " route request(s), and " + approvedCount + " have been approved. Your latest request is "
                    + latest.getSource() + " to " + latest.getDestination() + " on " + latest.getTravelDate()
                    + " with status " + latest.getStatus() + ".";
        }

        if (containsAny(normalized, "login", "sign in", "register", "signup", "account")) {
            return "Create your account on the Register page, then sign in from the Login page. After sign-in, you can search flights, complete payment, and manage reservations from your dashboard.";
        }

        if (containsAny(normalized, "payment", "checkout", "pay")) {
            return "After selecting a flight, continue to the payment page to review your itinerary and confirm secure checkout. If payment fails, keep your session active and retry from the reservation flow.";
        }

        if (containsAny(normalized, "admin", "operations", "console")) {
            return "The Operations Console is designed for authorized staff to review messages, bookings, route requests, and flight inventory.";
        }

        if (containsAny(normalized, "contact", "support", "help")) {
            return "You can use the contact form on the home page for support. Messages are delivered directly to the operations inbox for follow-up.";
        }

        if (containsAny(normalized, "flight", "search", "route", "fare")) {
            return "Use the Flight Search page to enter your origin, destination, and travel date. If no route is available, submit a route request and the operations team can review demand and add service.";
        }

        return "I can assist with reservations, route requests, payments, account access, dashboard information, and support. You may ask about your bookings, requested routes, or payment guidance.";
    }

    private boolean containsAny(String message, String... keywords) {
        for (String keyword : keywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private Long extractUserId(String authorization) {
        if (authorization == null || authorization.isBlank() || !authorization.startsWith("Bearer ")) {
            return null;
        }
        String token = authorization.substring("Bearer ".length()).trim();
        return userAuthService.getUserIdFromToken(token);
    }
}

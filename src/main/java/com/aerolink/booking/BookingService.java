package com.aerolink.booking;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.aerolink.request.FlightRequestRow;
import com.aerolink.request.FlightRequestService;

import java.util.List;

@Service
public class BookingService {

    private final JdbcTemplate jdbcTemplate;
    private final FlightRequestService flightRequestService;

    public BookingService(JdbcTemplate jdbcTemplate, FlightRequestService flightRequestService) {
        this.jdbcTemplate = jdbcTemplate;
        this.flightRequestService = flightRequestService;
    }

    @Transactional
    public void save(BookingRequest request, Long currentUserId) {
        Integer availableSeats = jdbcTemplate.queryForObject(
                "SELECT available_seats FROM flights WHERE id = ?",
                Integer.class,
                request.getFlightId()
        );

        if (availableSeats == null || availableSeats <= 0) {
            throw new IllegalStateException("No seats available for this flight.");
        }

        Long userId = currentUserId;

        if (userId == null) {
            userId = jdbcTemplate.query(
                    "SELECT id FROM users WHERE email = ? LIMIT 1",
                    rs -> rs.next() ? rs.getLong("id") : null,
                    request.getPassengerEmail()
            );
        }

        if (userId == null) {
            jdbcTemplate.update(
                    "INSERT INTO users (name, email, password) VALUES (?, ?, ?)",
                    request.getPassengerName(),
                    request.getPassengerEmail(),
                    "guest-booking"
            );
            userId = jdbcTemplate.query(
                    "SELECT id FROM users WHERE email = ? LIMIT 1",
                    rs -> rs.next() ? rs.getLong("id") : null,
                    request.getPassengerEmail()
            );
        } else {
            jdbcTemplate.update(
                    "UPDATE users SET name = ? WHERE id = ?",
                    request.getPassengerName(),
                    userId
            );
        }

        String seatNo = "S" + availableSeats;
        jdbcTemplate.update(
                "INSERT INTO bookings (user_id, flight_id, seat_no, class) VALUES (?, ?, ?, ?)",
                userId,
                request.getFlightId(),
                seatNo,
                request.getSeatClass()
        );

        jdbcTemplate.update(
                "UPDATE flights SET available_seats = available_seats - 1 WHERE id = ? AND available_seats > 0",
                request.getFlightId()
        );
    }

    public List<FlightRequestRow> findFlightRequestsByEmail(String email) {
        return flightRequestService.findByRequestedEmail(email);
    }

    public List<BookingRow> findAll() {
        String sql = baseQuery() + " ORDER BY b.id DESC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs));
    }

    public List<BookingRow> findByUserId(Long userId) {
        String sql = baseQuery() + " WHERE b.user_id = ? ORDER BY b.id DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs), userId);
    }

    private String baseQuery() {
        return """
                SELECT b.id,
                       u.name AS passenger_name,
                       u.email AS passenger_email,
                       f.airline,
                       f.source,
                       f.destination,
                       f.travel_date,
                       f.travel_time,
                       b.seat_no,
                       b.class,
                       f.price,
                       b.booking_date
                FROM bookings b
                JOIN users u ON u.id = b.user_id
                JOIN flights f ON f.id = b.flight_id
                """;
    }

    private BookingRow mapRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        BookingRow row = new BookingRow();
        row.setId(rs.getLong("id"));
        row.setPassengerName(rs.getString("passenger_name"));
        row.setPassengerEmail(rs.getString("passenger_email"));
        row.setAirline(rs.getString("airline"));
        row.setSource(rs.getString("source"));
        row.setDestination(rs.getString("destination"));
        row.setTravelDate(rs.getDate("travel_date").toLocalDate());
        row.setTravelTime(rs.getTime("travel_time").toLocalTime());
        row.setSeatNo(rs.getString("seat_no"));
        row.setSeatClass(rs.getString("class"));
        row.setPrice(rs.getInt("price"));
        row.setBookingDate(rs.getTimestamp("booking_date").toLocalDateTime());
        return row;
    }
}

package com.aerolink.flight;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

@Service
public class FlightService {

    private final JdbcTemplate jdbcTemplate;

    public FlightService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<FlightRow> search(String source, String destination, String date) {
        String sql = """
                SELECT id, airline, source, destination, travel_date, travel_time, price, available_seats, status
                FROM flights
                WHERE LOWER(source) = LOWER(?) AND LOWER(destination) = LOWER(?) AND travel_date = ?
                ORDER BY travel_time ASC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs), source, destination, date);
    }

    public List<FlightRow> findAll() {
        String sql = """
                SELECT id, airline, source, destination, travel_date, travel_time, price, available_seats, status
                FROM flights
                ORDER BY travel_date ASC, travel_time ASC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs));
    }

    public Long create(FlightCreateRequest request) {
        String rawTravelTime = request.getTravelTime();
        final String travelTime = rawTravelTime != null && rawTravelTime.length() == 5
                ? rawTravelTime + ":00"
                : rawTravelTime;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO flights (airline, source, destination, travel_date, travel_time, price, total_seats, available_seats, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, request.getAirline());
            ps.setString(2, request.getSource());
            ps.setString(3, request.getDestination());
            ps.setString(4, request.getTravelDate());
            ps.setString(5, travelTime);
            ps.setInt(6, request.getPrice());
            ps.setInt(7, request.getTotalSeats());
            ps.setInt(8, request.getTotalSeats());
            ps.setString(9, request.getStatus());
            return ps;
        }, keyHolder);
        return keyHolder.getKey() == null ? null : keyHolder.getKey().longValue();
    }

    public Map<String, Object> stats() {
        Integer totalFlights = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM flights", Integer.class);
        Integer totalBookings = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bookings", Integer.class);
        Integer totalUsers = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
        Integer totalMessages = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM contact_messages", Integer.class);
        Integer activeFlights = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM flights WHERE status = 'Scheduled'", Integer.class);

        return Map.of(
                "totalFlights", totalFlights == null ? 0 : totalFlights,
                "totalBookings", totalBookings == null ? 0 : totalBookings,
                "totalUsers", totalUsers == null ? 0 : totalUsers,
                "totalMessages", totalMessages == null ? 0 : totalMessages,
                "activeFlights", activeFlights == null ? 0 : activeFlights
        );
    }

    private FlightRow mapRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        FlightRow row = new FlightRow();
        row.setId(rs.getLong("id"));
        row.setAirline(rs.getString("airline"));
        row.setSource(rs.getString("source"));
        row.setDestination(rs.getString("destination"));
        row.setTravelDate(rs.getDate("travel_date").toLocalDate());
        row.setTravelTime(rs.getTime("travel_time").toLocalTime());
        row.setPrice(rs.getInt("price"));
        row.setAvailableSeats(rs.getInt("available_seats"));
        row.setStatus(rs.getString("status"));
        return row;
    }
}

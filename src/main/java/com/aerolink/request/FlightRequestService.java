package com.aerolink.request;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlightRequestService {

    private final JdbcTemplate jdbcTemplate;

    public FlightRequestService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void create(FlightRequestCreateRequest request) {
        jdbcTemplate.update(
                "INSERT INTO flight_requests (source, destination, travel_date, requested_by_name, requested_by_email, status) VALUES (?, ?, ?, ?, ?, 'Pending')",
                request.getSource(),
                request.getDestination(),
                request.getTravelDate(),
                request.getRequestedByName(),
                request.getRequestedByEmail()
        );
    }

    public List<FlightRequestRow> findAll() {
        return findRows("""
                SELECT id, source, destination, travel_date, requested_by_name, requested_by_email, status, resolved_flight_id, created_at, resolved_at
                FROM flight_requests
                ORDER BY id DESC
                """);
    }

    public List<FlightRequestRow> findPending() {
        String sql = """
                SELECT id, source, destination, travel_date, requested_by_name, requested_by_email, status, resolved_flight_id, created_at, resolved_at
                FROM flight_requests
                WHERE status = 'Pending'
                ORDER BY id DESC
                """;
        return findRows(sql);
    }

    public List<FlightRequestRow> findByRequestedEmail(String email) {
        String sql = """
                SELECT id, source, destination, travel_date, requested_by_name, requested_by_email, status, resolved_flight_id, created_at, resolved_at
                FROM flight_requests
                WHERE requested_by_email = ?
                ORDER BY id DESC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs), email);
    }

    public void markApproved(Long requestId, Long flightId) {
        jdbcTemplate.update(
                "UPDATE flight_requests SET status = 'Approved', resolved_flight_id = ?, resolved_at = CURRENT_TIMESTAMP WHERE id = ?",
                flightId,
                requestId
        );
    }

    private List<FlightRequestRow> findRows(String sql) {
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs));
    }

    private FlightRequestRow mapRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        FlightRequestRow row = new FlightRequestRow();
        row.setId(rs.getLong("id"));
        row.setSource(rs.getString("source"));
        row.setDestination(rs.getString("destination"));
        row.setTravelDate(rs.getDate("travel_date").toLocalDate());
        row.setRequestedByName(rs.getString("requested_by_name"));
        row.setRequestedByEmail(rs.getString("requested_by_email"));
        row.setStatus(rs.getString("status"));
        Long resolvedFlightId = rs.getLong("resolved_flight_id");
        row.setResolvedFlightId(rs.wasNull() ? null : resolvedFlightId);
        row.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        java.sql.Timestamp resolvedAt = rs.getTimestamp("resolved_at");
        row.setResolvedAt(resolvedAt == null ? null : resolvedAt.toLocalDateTime());
        return row;
    }
}

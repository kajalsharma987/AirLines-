package com.aerolink.contact;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {

    private final JdbcTemplate jdbcTemplate;

    public ContactService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(ContactMessage message) {
        String sql = "INSERT INTO contact_messages (name, email, phone, message) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, message.getName(), message.getEmail(), message.getPhone(), message.getMessage());
    }

    public List<ContactMessageRow> findAll() {
        String sql = "SELECT id, name, email, phone, message, created_at FROM contact_messages ORDER BY id DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ContactMessageRow row = new ContactMessageRow();
            row.setId(rs.getLong("id"));
            row.setName(rs.getString("name"));
            row.setEmail(rs.getString("email"));
            row.setPhone(rs.getString("phone"));
            row.setMessage(rs.getString("message"));
            row.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return row;
        });
    }
}

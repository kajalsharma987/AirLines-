package com.aerolink.user;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;

@Service
public class UserAuthService {

    private final JdbcTemplate jdbcTemplate;
    private final Map<String, Long> tokenToUserId = new ConcurrentHashMap<>();

    public UserAuthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void signup(UserSignupRequest request) {
        Integer existing = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?",
                Integer.class,
                request.getEmail()
        );
        if (existing != null && existing > 0) {
            throw new IllegalStateException("Email already registered.");
        }

        jdbcTemplate.update(
                "INSERT INTO users (name, email, password) VALUES (?, ?, ?)",
                request.getName(),
                request.getEmail(),
                request.getPassword()
        );
    }

    public String login(UserLoginRequest request) {
        Long userId = jdbcTemplate.query(
                "SELECT id FROM users WHERE email = ? AND password = ? LIMIT 1",
                rs -> rs.next() ? rs.getLong("id") : null,
                request.getEmail(),
                request.getPassword()
        );

        if (userId == null) {
            return null;
        }

        String token = UUID.randomUUID().toString();
        tokenToUserId.put(token, userId);
        return token;
    }

    public Long getUserIdFromToken(String token) {
        return token == null ? null : tokenToUserId.get(token);
    }

    public UserProfile getProfile(Long userId) {
        return jdbcTemplate.query(
                "SELECT id, name, email FROM users WHERE id = ?",
                rs -> {
                    if (!rs.next()) {
                        return null;
                    }
                    UserProfile profile = new UserProfile();
                    profile.setId(rs.getLong("id"));
                    profile.setName(rs.getString("name"));
                    profile.setEmail(rs.getString("email"));
                    return profile;
                },
                userId
        );
    }

    public List<UserProfile> findAllProfiles() {
        return jdbcTemplate.query(
                "SELECT id, name, email FROM users ORDER BY id DESC",
                (rs, rowNum) -> {
                    UserProfile profile = new UserProfile();
                    profile.setId(rs.getLong("id"));
                    profile.setName(rs.getString("name"));
                    profile.setEmail(rs.getString("email"));
                    return profile;
                }
        );
    }
}

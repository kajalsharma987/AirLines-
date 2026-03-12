package com.aerolink.admin;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AdminAuthService {

    private final JdbcTemplate jdbcTemplate;
    private final Set<String> validTokens = ConcurrentHashMap.newKeySet();

    public AdminAuthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String login(String username, String password) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM admins WHERE username = ? AND password = ?",
                Integer.class,
                username,
                password
        );

        if (count == null || count == 0) {
            return null;
        }

        String token = UUID.randomUUID().toString();
        validTokens.add(token);
        return token;
    }

    public boolean isTokenValid(String token) {
        return token != null && validTokens.contains(token);
    }
}

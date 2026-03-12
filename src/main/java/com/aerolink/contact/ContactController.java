package com.aerolink.contact;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin(origins = "*")
public class ContactController {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create(@RequestBody ContactMessage message) {
        if (message == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid request body."));
        }

        message.setName(clean(message.getName()));
        message.setEmail(clean(message.getEmail()));
        message.setPhone(clean(message.getPhone()));
        message.setMessage(clean(message.getMessage()));

        if (isBlank(message.getName()) || isBlank(message.getEmail()) || isBlank(message.getPhone()) || isBlank(message.getMessage())) {
            return ResponseEntity.badRequest().body(Map.of("message", "All fields are required."));
        }
        if (!EMAIL_PATTERN.matcher(message.getEmail()).matches()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid email format."));
        }
        if (!PHONE_PATTERN.matcher(message.getPhone()).matches()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Phone must be 10 to 15 digits."));
        }

        contactService.save(message);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Message saved successfully."));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }
}

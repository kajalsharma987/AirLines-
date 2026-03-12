package com.aerolink.contact;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/content.php")
@CrossOrigin(origins = "*")
public class LegacyContactController {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final ContactService contactService;

    public LegacyContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<Map<String, String>> submit(
            @RequestParam(name = "fname", required = false) String name,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "pass", required = false) String phone,
            @RequestParam(name = "msg", required = false) String message
    ) {
        ContactMessage payload = new ContactMessage();
        payload.setName(clean(name));
        payload.setEmail(clean(email));
        payload.setPhone(clean(phone));
        payload.setMessage(clean(message));

        if (isBlank(payload.getName()) || isBlank(payload.getEmail()) || isBlank(payload.getPhone()) || isBlank(payload.getMessage())) {
            return ResponseEntity.badRequest().body(Map.of("message", "All fields are required."));
        }
        if (!EMAIL_PATTERN.matcher(payload.getEmail()).matches()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid email format."));
        }
        if (!PHONE_PATTERN.matcher(payload.getPhone()).matches()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Phone must be 10 to 15 digits."));
        }

        contactService.save(payload);
        return ResponseEntity.ok(Map.of("message", "Message saved successfully."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handle(Exception exception) {
        return ResponseEntity.internalServerError().body(Map.of("message", exception.getMessage() == null ? "Internal server error." : exception.getMessage()));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }
}

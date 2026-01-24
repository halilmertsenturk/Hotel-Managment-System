package com.hms.dto;

/**
 * DTO for authentication response containing JWT token.
 */
public record AuthResponse(
        String token,
        String email,
        String type
) {
    public AuthResponse(String token, String email) {
        this(token, email, "Bearer");
    }
}

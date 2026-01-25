package com.hms.dto;

import java.time.Instant;

/**
 * DTO for guest response data.
 */
public record GuestResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String fullName,
        Instant createdAt,
        Instant updatedAt
) {
}

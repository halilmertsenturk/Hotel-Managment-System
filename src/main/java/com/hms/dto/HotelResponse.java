package com.hms.dto;

import java.time.Instant;

/**
 * DTO for hotel response data.
 */
public record HotelResponse(
        Long id,
        String name,
        String address,
        String city,
        String state,
        String country,
        String postalCode,
        String phone,
        String email,
        Instant createdAt,
        Instant updatedAt
) {
}

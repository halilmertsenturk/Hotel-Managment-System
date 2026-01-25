package com.hms.dto;

import com.hms.domain.RoomStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for room response data.
 */
public record RoomResponse(
        Long id,
        String roomNumber,
        String roomType,
        Integer capacity,
        BigDecimal pricePerNight,
        RoomStatus status,
        Long hotelId,
        String hotelName,
        Instant createdAt,
        Instant updatedAt
) {
}

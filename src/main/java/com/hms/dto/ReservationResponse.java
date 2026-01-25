package com.hms.dto;

import com.hms.domain.ReservationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * DTO for reservation response data.
 */
public record ReservationResponse(
        Long id,
        Long roomId,
        String roomNumber,
        String roomType,
        Long guestId,
        String guestName,
        String guestEmail,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        ReservationStatus status,
        BigDecimal totalPrice,
        Instant createdAt,
        Instant updatedAt
) {
}

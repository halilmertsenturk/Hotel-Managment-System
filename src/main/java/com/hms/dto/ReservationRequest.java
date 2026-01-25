package com.hms.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * DTO for creating and updating reservations.
 */
public record ReservationRequest(
        @NotNull(message = "Room ID is required")
        Long roomId,

        @NotNull(message = "Guest ID is required")
        Long guestId,

        @NotNull(message = "Check-in date is required")
        LocalDate checkInDate,

        @NotNull(message = "Check-out date is required")
        LocalDate checkOutDate
) {
}

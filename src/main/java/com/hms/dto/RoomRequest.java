package com.hms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO for creating and updating rooms.
 */
public record RoomRequest(
        @NotBlank(message = "Room number is required")
        @Size(max = 50, message = "Room number must not exceed 50 characters")
        String roomNumber,

        @NotBlank(message = "Room type is required")
        @Size(max = 100, message = "Room type must not exceed 100 characters")
        String roomType,

        @NotNull(message = "Capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        Integer capacity,

        @NotNull(message = "Price per night is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        BigDecimal pricePerNight,

        @NotNull(message = "Hotel ID is required")
        Long hotelId
) {
}

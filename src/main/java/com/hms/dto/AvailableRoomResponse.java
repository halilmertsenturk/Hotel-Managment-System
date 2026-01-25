package com.hms.dto;

import java.math.BigDecimal;

/**
 * DTO for available room response.
 */
public record AvailableRoomResponse(
        Long id,
        String roomNumber,
        String roomType,
        Integer capacity,
        BigDecimal pricePerNight,
        Long hotelId,
        String hotelName
) {
}

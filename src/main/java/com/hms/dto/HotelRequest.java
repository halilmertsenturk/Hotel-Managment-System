package com.hms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating and updating hotels.
 */
public record HotelRequest(
        @NotBlank(message = "Hotel name is required")
        @Size(max = 255, message = "Hotel name must not exceed 255 characters")
        String name,

        @Size(max = 500, message = "Address must not exceed 500 characters")
        String address,

        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        @Size(max = 100, message = "State must not exceed 100 characters")
        String state,

        @Size(max = 100, message = "Country must not exceed 100 characters")
        String country,

        @Size(max = 20, message = "Postal code must not exceed 20 characters")
        String postalCode,

        @Size(max = 50, message = "Phone must not exceed 50 characters")
        String phone,

        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email
) {
}

package com.hms.api;

import com.hms.dto.HotelRequest;
import com.hms.dto.HotelResponse;
import com.hms.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for hotel management endpoints.
 * Role-based authorization:
 * - CREATE/UPDATE/DELETE: ADMIN, MANAGER
 * - READ: Authenticated users
 */
@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    /**
     * Create a new hotel.
     * Requires ADMIN or MANAGER role.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<HotelResponse> create(@Valid @RequestBody HotelRequest request) {
        HotelResponse response = hotelService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all hotels.
     * Requires authentication.
     */
    @GetMapping
    public ResponseEntity<List<HotelResponse>> getAll() {
        List<HotelResponse> hotels = hotelService.findAll();
        return ResponseEntity.ok(hotels);
    }

    /**
     * Get hotel by ID.
     * Requires authentication.
     */
    @GetMapping("/{id}")
    public ResponseEntity<HotelResponse> getById(@PathVariable Long id) {
        HotelResponse hotel = hotelService.findById(id);
        return ResponseEntity.ok(hotel);
    }

    /**
     * Update hotel by ID.
     * Requires ADMIN or MANAGER role.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<HotelResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody HotelRequest request
    ) {
        HotelResponse response = hotelService.update(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete hotel by ID.
     * Requires ADMIN or MANAGER role.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        hotelService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

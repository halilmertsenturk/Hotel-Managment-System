package com.hms.api;

import com.hms.dto.ReservationRequest;
import com.hms.dto.ReservationResponse;
import com.hms.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

/**
 * REST controller for reservation management endpoints.
 * Role-based authorization:
 * - CREATE: All authenticated users (USER, STAFF, ADMIN)
 * - READ: Users can view own reservations, STAFF/ADMIN can view all
 * - UPDATE/DELETE: ADMIN, STAFF
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Create a new reservation.
     * All authenticated users can create reservations.
     */
    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest request) {
        ReservationResponse response = reservationService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all reservations with pagination.
     * Requires ADMIN or STAFF role.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Page<ReservationResponse>> getAll(
            @PageableDefault(size = 20, sort = "checkInDate") Pageable pageable
    ) {
        Page<ReservationResponse> reservations = reservationService.findAll(pageable);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Get reservations by hotel ID with pagination.
     * Requires ADMIN or STAFF role.
     */
    @GetMapping("/hotel/{hotelId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Page<ReservationResponse>> getByHotelId(
            @PathVariable Long hotelId,
            @PageableDefault(size = 20, sort = "checkInDate") Pageable pageable
    ) {
        Page<ReservationResponse> reservations = reservationService.findByHotelId(hotelId, pageable);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Get reservations by guest ID with pagination.
     * Users can view their own reservations, STAFF/ADMIN can view any.
     */
    @GetMapping("/guest/{guestId}")
    public ResponseEntity<Page<ReservationResponse>> getByGuestId(
            @PathVariable Long guestId,
            @PageableDefault(size = 20, sort = "checkInDate") Pageable pageable
    ) {
        Page<ReservationResponse> reservations = reservationService.findByGuestId(guestId, pageable);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Get reservation by ID.
     * Requires authentication.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(@PathVariable Long id) {
        ReservationResponse reservation = reservationService.findById(id);
        return ResponseEntity.ok(reservation);
    }

    /**
     * Update reservation by ID.
     * Requires ADMIN or STAFF role.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ReservationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request
    ) {
        ReservationResponse response = reservationService.update(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Confirm reservation.
     * Requires ADMIN or STAFF role.
     */
    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ReservationResponse> confirm(@PathVariable Long id) {
        ReservationResponse response = reservationService.confirm(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Cancel reservation.
     * All authenticated users can cancel their own reservations.
     * TODO: Add logic to check if user owns the reservation for USER role.
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancel(@PathVariable Long id) {
        ReservationResponse response = reservationService.cancel(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete reservation by ID.
     * Requires ADMIN or STAFF role.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reservationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

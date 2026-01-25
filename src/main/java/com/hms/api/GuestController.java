package com.hms.api;

import com.hms.dto.GuestRequest;
import com.hms.dto.GuestResponse;
import com.hms.service.GuestService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for guest management endpoints.
 * Role-based authorization:
 * - CREATE/UPDATE/DELETE: ADMIN, STAFF
 * - READ: Authenticated users
 */
@RestController
@RequestMapping("/api/guests")
public class GuestController {

    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    /**
     * Create a new guest.
     * Requires ADMIN or STAFF role.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<GuestResponse> create(@Valid @RequestBody GuestRequest request) {
        GuestResponse response = guestService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all guests with pagination and optional search.
     * Requires authentication.
     */
    @GetMapping
    public ResponseEntity<Page<GuestResponse>> getAll(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "lastName") Pageable pageable
    ) {
        Page<GuestResponse> guests = guestService.findAll(search, pageable);
        return ResponseEntity.ok(guests);
    }

    /**
     * Get guest by ID.
     * Requires authentication.
     */
    @GetMapping("/{id}")
    public ResponseEntity<GuestResponse> getById(@PathVariable Long id) {
        GuestResponse guest = guestService.findById(id);
        return ResponseEntity.ok(guest);
    }

    /**
     * Get guest by email.
     * Requires authentication.
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<GuestResponse> getByEmail(@PathVariable String email) {
        GuestResponse guest = guestService.findByEmail(email);
        return ResponseEntity.ok(guest);
    }

    /**
     * Update guest by ID.
     * Requires ADMIN or STAFF role.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<GuestResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody GuestRequest request
    ) {
        GuestResponse response = guestService.update(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete guest by ID.
     * Requires ADMIN or STAFF role.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        guestService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

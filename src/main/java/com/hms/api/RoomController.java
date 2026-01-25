package com.hms.api;

import com.hms.dto.AvailableRoomResponse;
import com.hms.dto.RoomRequest;
import com.hms.dto.RoomResponse;
import com.hms.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for room management endpoints.
 * Role-based authorization:
 * - CREATE/UPDATE/DELETE: ADMIN, STAFF
 * - READ: Authenticated users
 */
@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * Create a new room.
     * Requires ADMIN or STAFF role.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<RoomResponse> create(@Valid @RequestBody RoomRequest request) {
        RoomResponse response = roomService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all rooms with pagination.
     * Requires authentication.
     */
    @GetMapping
    public ResponseEntity<Page<RoomResponse>> getAll(
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        Page<RoomResponse> rooms = roomService.findAll(pageable);
        return ResponseEntity.ok(rooms);
    }

    /**
     * Get rooms by hotel ID with pagination.
     * Requires authentication.
     */
    @GetMapping("/hotel/{hotelId}")
    public ResponseEntity<Page<RoomResponse>> getByHotelId(
            @PathVariable Long hotelId,
            @PageableDefault(size = 20, sort = "roomNumber") Pageable pageable
    ) {
        Page<RoomResponse> rooms = roomService.findByHotelId(hotelId, pageable);
        return ResponseEntity.ok(rooms);
    }

    /**
     * Get available rooms for a hotel between dates.
     * Requires authentication.
     */
    @GetMapping("/available")
    public ResponseEntity<List<AvailableRoomResponse>> getAvailableRooms(
            @RequestParam Long hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut
    ) {
        List<AvailableRoomResponse> rooms = roomService.findAvailableRooms(hotelId, checkIn, checkOut);
        return ResponseEntity.ok(rooms);
    }

    /**
     * Get room by ID.
     * Requires authentication.
     */
    @GetMapping("/{id}")
    public ResponseEntity<RoomResponse> getById(@PathVariable Long id) {
        RoomResponse room = roomService.findById(id);
        return ResponseEntity.ok(room);
    }

    /**
     * Update room by ID.
     * Requires ADMIN or STAFF role.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<RoomResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody RoomRequest request
    ) {
        RoomResponse response = roomService.update(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete room by ID.
     * Requires ADMIN or STAFF role.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

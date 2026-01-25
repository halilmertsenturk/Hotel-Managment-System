package com.hms.service;

import com.hms.domain.Guest;
import com.hms.domain.Reservation;
import com.hms.domain.ReservationStatus;
import com.hms.domain.Room;
import com.hms.dto.ReservationRequest;
import com.hms.dto.ReservationResponse;
import com.hms.exception.BusinessRuleViolationException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.GuestRepository;
import com.hms.repository.ReservationRepository;
import com.hms.repository.RoomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Service for reservation management operations.
 */
@Service
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            RoomRepository roomRepository,
            GuestRepository guestRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.guestRepository = guestRepository;
    }

    /**
     * Create a new reservation.
     * Validates dates and prevents overlapping reservations.
     */
    public ReservationResponse create(ReservationRequest request) {
        // Validate dates
        validateDates(request.checkInDate(), request.checkOutDate());

        // Load entities
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", request.roomId()));

        Guest guest = guestRepository.findById(request.guestId())
                .orElseThrow(() -> new ResourceNotFoundException("Guest", request.guestId()));

        // Check if room is available
        if (room.getStatus() != com.hms.domain.RoomStatus.AVAILABLE) {
            throw new BusinessRuleViolationException(
                    "Room " + room.getRoomNumber() + " is not available (status: " + room.getStatus() + ")"
            );
        }

        // Check for overlapping reservations
        if (reservationRepository.hasOverlappingReservation(
                request.roomId(),
                request.checkInDate(),
                request.checkOutDate(),
                null
        )) {
            throw new BusinessRuleViolationException(
                    "Room is already reserved for the selected dates"
            );
        }

        // Create reservation
        Reservation reservation = new Reservation(room, guest, request.checkInDate(), request.checkOutDate());

        // Calculate total price
        long nights = ChronoUnit.DAYS.between(request.checkInDate(), request.checkOutDate());
        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
        reservation.setTotalPrice(totalPrice);

        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    /**
     * Find reservation by ID.
     */
    @Transactional(readOnly = true)
    public ReservationResponse findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return toResponse(reservation);
    }

    /**
     * Find all reservations for a guest with pagination.
     */
    @Transactional(readOnly = true)
    public Page<ReservationResponse> findByGuestId(Long guestId, Pageable pageable) {
        return reservationRepository.findByGuestId(guestId, pageable)
                .map(this::toResponse);
    }

    /**
     * Find all reservations for a hotel with pagination.
     */
    @Transactional(readOnly = true)
    public Page<ReservationResponse> findByHotelId(Long hotelId, Pageable pageable) {
        return reservationRepository.findByRoomHotelId(hotelId, pageable)
                .map(this::toResponse);
    }

    /**
     * Find all reservations with pagination.
     */
    @Transactional(readOnly = true)
    public Page<ReservationResponse> findAll(Pageable pageable) {
        return reservationRepository.findAll(pageable)
                .map(this::toResponse);
    }

    /**
     * Update reservation by ID.
     * Validates dates and prevents overlapping reservations.
     */
    public ReservationResponse update(Long id, ReservationRequest request) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        // Validate dates
        validateDates(request.checkInDate(), request.checkOutDate());

        // Load entities
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", request.roomId()));

        Guest guest = guestRepository.findById(request.guestId())
                .orElseThrow(() -> new ResourceNotFoundException("Guest", request.guestId()));

        // Check if reservation can be modified
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessRuleViolationException("Cannot modify a cancelled reservation");
        }

        // Check for overlapping reservations (excluding current reservation)
        if (reservationRepository.hasOverlappingReservation(
                request.roomId(),
                request.checkInDate(),
                request.checkOutDate(),
                id
        )) {
            throw new BusinessRuleViolationException(
                    "Room is already reserved for the selected dates"
            );
        }

        // Update reservation
        reservation.setRoom(room);
        reservation.setGuest(guest);
        reservation.setCheckInDate(request.checkInDate());
        reservation.setCheckOutDate(request.checkOutDate());

        // Recalculate total price
        long nights = ChronoUnit.DAYS.between(request.checkInDate(), request.checkOutDate());
        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
        reservation.setTotalPrice(totalPrice);

        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * Confirm reservation.
     */
    public ReservationResponse confirm(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() != ReservationStatus.CREATED) {
            throw new BusinessRuleViolationException(
                    "Only CREATED reservations can be confirmed"
            );
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * Cancel reservation.
     */
    public ReservationResponse cancel(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessRuleViolationException("Reservation is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * Delete reservation by ID.
     */
    public void delete(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        reservationRepository.delete(reservation);
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn.isAfter(checkOut) || checkIn.isEqual(checkOut)) {
            throw new BusinessRuleViolationException("Check-out date must be after check-in date");
        }

        if (checkIn.isBefore(LocalDate.now())) {
            throw new BusinessRuleViolationException("Check-in date cannot be in the past");
        }
    }

    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getRoom().getId(),
                reservation.getRoom().getRoomNumber(),
                reservation.getRoom().getRoomType(),
                reservation.getGuest().getId(),
                reservation.getGuest().getFullName(),
                reservation.getGuest().getEmail(),
                reservation.getCheckInDate(),
                reservation.getCheckOutDate(),
                reservation.getStatus(),
                reservation.getTotalPrice(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }
}

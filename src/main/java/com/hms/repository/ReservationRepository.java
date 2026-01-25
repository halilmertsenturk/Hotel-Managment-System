package com.hms.repository;

import com.hms.domain.Reservation;
import com.hms.domain.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for Reservation entity operations.
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Page<Reservation> findByGuestId(Long guestId, Pageable pageable);

    Page<Reservation> findByRoomHotelId(Long hotelId, Pageable pageable);

    List<Reservation> findByRoomIdAndStatusNot(Long roomId, ReservationStatus status);

    /**
     * Check if there are overlapping reservations for a room.
     * Excludes the current reservation (if updating) and cancelled reservations.
     */
    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
           "WHERE r.room.id = :roomId " +
           "AND r.status != 'CANCELLED' " +
           "AND (:excludeReservationId IS NULL OR r.id != :excludeReservationId) " +
           "AND (r.checkInDate < :checkOut AND r.checkOutDate > :checkIn)")
    boolean hasOverlappingReservation(
            @Param("roomId") Long roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("excludeReservationId") Long excludeReservationId
    );

    /**
     * Find all overlapping reservations for a room.
     */
    @Query("SELECT r FROM Reservation r " +
           "WHERE r.room.id = :roomId " +
           "AND r.status != 'CANCELLED' " +
           "AND (:excludeReservationId IS NULL OR r.id != :excludeReservationId) " +
           "AND (r.checkInDate < :checkOut AND r.checkOutDate > :checkIn)")
    List<Reservation> findOverlappingReservations(
            @Param("roomId") Long roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("excludeReservationId") Long excludeReservationId
    );
}

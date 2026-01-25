package com.hms.repository;

import com.hms.domain.Room;
import com.hms.domain.RoomStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Room entity operations.
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    Page<Room> findByHotelId(Long hotelId, Pageable pageable);

    List<Room> findByHotelIdAndStatus(Long hotelId, RoomStatus status);

    Optional<Room> findByHotelIdAndRoomNumber(Long hotelId, String roomNumber);

    boolean existsByHotelIdAndRoomNumber(Long hotelId, String roomNumber);

    /**
     * Find available rooms for a hotel between check-in and check-out dates.
     * Excludes rooms with overlapping reservations (excluding cancelled ones).
     */
    @Query("SELECT r FROM Room r WHERE r.hotel.id = :hotelId " +
           "AND r.status = 'AVAILABLE' " +
           "AND r.id NOT IN (" +
           "  SELECT res.room.id FROM Reservation res " +
           "  WHERE res.room.hotel.id = :hotelId " +
           "  AND res.status != 'CANCELLED' " +
           "  AND (res.checkInDate < :checkOut AND res.checkOutDate > :checkIn)" +
           ")")
    List<Room> findAvailableRooms(
            @Param("hotelId") Long hotelId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut
    );
}

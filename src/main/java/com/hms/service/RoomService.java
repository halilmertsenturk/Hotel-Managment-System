package com.hms.service;

import com.hms.domain.Hotel;
import com.hms.domain.Room;
import com.hms.domain.RoomStatus;
import com.hms.dto.AvailableRoomResponse;
import com.hms.dto.RoomRequest;
import com.hms.dto.RoomResponse;
import com.hms.exception.BusinessRuleViolationException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.HotelRepository;
import com.hms.repository.RoomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for room management operations.
 */
@Service
@Transactional
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    public RoomService(RoomRepository roomRepository, HotelRepository hotelRepository) {
        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
    }

    /**
     * Create a new room.
     */
    public RoomResponse create(RoomRequest request) {
        Hotel hotel = hotelRepository.findById(request.hotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", request.hotelId()));

        if (roomRepository.existsByHotelIdAndRoomNumber(request.hotelId(), request.roomNumber())) {
            throw new BusinessRuleViolationException(
                    "Room number " + request.roomNumber() + " already exists in this hotel"
            );
        }

        Room room = new Room(
                request.roomNumber(),
                request.roomType(),
                request.capacity(),
                request.pricePerNight(),
                hotel
        );

        Room saved = roomRepository.save(room);
        return toResponse(saved);
    }

    /**
     * Find room by ID.
     */
    @Transactional(readOnly = true)
    public RoomResponse findById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        return toResponse(room);
    }

    /**
     * Find all rooms for a hotel with pagination.
     */
    @Transactional(readOnly = true)
    public Page<RoomResponse> findByHotelId(Long hotelId, Pageable pageable) {
        return roomRepository.findByHotelId(hotelId, pageable)
                .map(this::toResponse);
    }

    /**
     * Find all rooms with pagination.
     */
    @Transactional(readOnly = true)
    public Page<RoomResponse> findAll(Pageable pageable) {
        return roomRepository.findAll(pageable)
                .map(this::toResponse);
    }

    /**
     * Find available rooms for a hotel between check-in and check-out dates.
     */
    @Transactional(readOnly = true)
    public List<AvailableRoomResponse> findAvailableRooms(Long hotelId, LocalDate checkIn, LocalDate checkOut) {
        if (checkIn.isAfter(checkOut) || checkIn.isEqual(checkOut)) {
            throw new BusinessRuleViolationException("Check-out date must be after check-in date");
        }

        if (checkIn.isBefore(LocalDate.now())) {
            throw new BusinessRuleViolationException("Check-in date cannot be in the past");
        }

        List<Room> availableRooms = roomRepository.findAvailableRooms(hotelId, checkIn, checkOut);
        return availableRooms.stream()
                .map(this::toAvailableResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update room by ID.
     */
    public RoomResponse update(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));

        Hotel hotel = hotelRepository.findById(request.hotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", request.hotelId()));

        // Check if room number already exists (excluding current room)
        if (!room.getRoomNumber().equals(request.roomNumber()) &&
            roomRepository.existsByHotelIdAndRoomNumber(request.hotelId(), request.roomNumber())) {
            throw new BusinessRuleViolationException(
                    "Room number " + request.roomNumber() + " already exists in this hotel"
            );
        }

        room.setRoomNumber(request.roomNumber());
        room.setRoomType(request.roomType());
        room.setCapacity(request.capacity());
        room.setPricePerNight(request.pricePerNight());
        room.setHotel(hotel);

        Room updated = roomRepository.save(room);
        return toResponse(updated);
    }

    /**
     * Update room status.
     */
    public RoomResponse updateStatus(Long id, RoomStatus status) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        room.setStatus(status);
        Room updated = roomRepository.save(room);
        return toResponse(updated);
    }

    /**
     * Delete room by ID.
     */
    public void delete(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
        roomRepository.delete(room);
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getRoomNumber(),
                room.getRoomType(),
                room.getCapacity(),
                room.getPricePerNight(),
                room.getStatus(),
                room.getHotel().getId(),
                room.getHotel().getName(),
                room.getCreatedAt(),
                room.getUpdatedAt()
        );
    }

    private AvailableRoomResponse toAvailableResponse(Room room) {
        return new AvailableRoomResponse(
                room.getId(),
                room.getRoomNumber(),
                room.getRoomType(),
                room.getCapacity(),
                room.getPricePerNight(),
                room.getHotel().getId(),
                room.getHotel().getName()
        );
    }
}

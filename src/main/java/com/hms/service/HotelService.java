package com.hms.service;

import com.hms.domain.Hotel;
import com.hms.dto.HotelRequest;
import com.hms.dto.HotelResponse;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.HotelRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for hotel management operations.
 */
@Service
@Transactional
public class HotelService {

    private final HotelRepository hotelRepository;

    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    /**
     * Create a new hotel.
     */
    public HotelResponse create(HotelRequest request) {
        Hotel hotel = new Hotel(request.name());
        hotel.setAddress(request.address());
        hotel.setCity(request.city());
        hotel.setState(request.state());
        hotel.setCountry(request.country());
        hotel.setPostalCode(request.postalCode());
        hotel.setPhone(request.phone());
        hotel.setEmail(request.email());

        Hotel saved = hotelRepository.save(hotel);
        return toResponse(saved);
    }

    /**
     * Find hotel by ID.
     */
    @Transactional(readOnly = true)
    public HotelResponse findById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", id));
        return toResponse(hotel);
    }

    /**
     * Find all hotels.
     */
    @Transactional(readOnly = true)
    public List<HotelResponse> findAll() {
        return hotelRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Find all hotels with pagination.
     */
    @Transactional(readOnly = true)
    public Page<HotelResponse> findAll(Pageable pageable) {
        return hotelRepository.findAll(pageable)
                .map(this::toResponse);
    }

    /**
     * Update hotel by ID.
     */
    public HotelResponse update(Long id, HotelRequest request) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", id));

        hotel.setName(request.name());
        hotel.setAddress(request.address());
        hotel.setCity(request.city());
        hotel.setState(request.state());
        hotel.setCountry(request.country());
        hotel.setPostalCode(request.postalCode());
        hotel.setPhone(request.phone());
        hotel.setEmail(request.email());

        Hotel updated = hotelRepository.save(hotel);
        return toResponse(updated);
    }

    /**
     * Delete hotel by ID.
     */
    public void delete(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", id));
        hotelRepository.delete(hotel);
    }

    private HotelResponse toResponse(Hotel hotel) {
        return new HotelResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getAddress(),
                hotel.getCity(),
                hotel.getState(),
                hotel.getCountry(),
                hotel.getPostalCode(),
                hotel.getPhone(),
                hotel.getEmail(),
                hotel.getCreatedAt(),
                hotel.getUpdatedAt()
        );
    }
}

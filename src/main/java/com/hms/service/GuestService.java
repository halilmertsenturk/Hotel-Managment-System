package com.hms.service;

import com.hms.domain.Guest;
import com.hms.dto.GuestRequest;
import com.hms.dto.GuestResponse;
import com.hms.exception.BusinessRuleViolationException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.GuestRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for guest management operations.
 */
@Service
@Transactional
public class GuestService {

    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    /**
     * Create a new guest.
     */
    public GuestResponse create(GuestRequest request) {
        if (guestRepository.existsByEmail(request.email())) {
            throw new BusinessRuleViolationException("Guest with email " + request.email() + " already exists");
        }

        Guest guest = new Guest(
                request.firstName(),
                request.lastName(),
                request.email()
        );
        guest.setPhone(request.phone());

        Guest saved = guestRepository.save(guest);
        return toResponse(saved);
    }

    /**
     * Find guest by ID.
     */
    @Transactional(readOnly = true)
    public GuestResponse findById(Long id) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest", id));
        return toResponse(guest);
    }

    /**
     * Find guest by email.
     */
    @Transactional(readOnly = true)
    public GuestResponse findByEmail(String email) {
        Guest guest = guestRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Guest with email: " + email));
        return toResponse(guest);
    }

    /**
     * Find all guests with pagination and optional search.
     */
    @Transactional(readOnly = true)
    public Page<GuestResponse> findAll(String search, Pageable pageable) {
        if (search != null && !search.trim().isEmpty()) {
            return guestRepository.findByEmailContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                    search, search, search, pageable
            ).map(this::toResponse);
        }
        return guestRepository.findAll(pageable)
                .map(this::toResponse);
    }

    /**
     * Update guest by ID.
     */
    public GuestResponse update(Long id, GuestRequest request) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest", id));

        // Check if email is being changed and if new email already exists
        if (!guest.getEmail().equals(request.email()) &&
            guestRepository.existsByEmail(request.email())) {
            throw new BusinessRuleViolationException("Guest with email " + request.email() + " already exists");
        }

        guest.setFirstName(request.firstName());
        guest.setLastName(request.lastName());
        guest.setEmail(request.email());
        guest.setPhone(request.phone());

        Guest updated = guestRepository.save(guest);
        return toResponse(updated);
    }

    /**
     * Delete guest by ID.
     */
    public void delete(Long id) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest", id));
        guestRepository.delete(guest);
    }

    private GuestResponse toResponse(Guest guest) {
        return new GuestResponse(
                guest.getId(),
                guest.getFirstName(),
                guest.getLastName(),
                guest.getEmail(),
                guest.getPhone(),
                guest.getFullName(),
                guest.getCreatedAt(),
                guest.getUpdatedAt()
        );
    }
}

package com.hms.repository;

import com.hms.domain.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Hotel entity operations.
 */
@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    /**
     * Find hotel by name (case-insensitive).
     */
    Optional<Hotel> findByNameIgnoreCase(String name);

    /**
     * Check if hotel exists by name (case-insensitive).
     */
    boolean existsByNameIgnoreCase(String name);
}

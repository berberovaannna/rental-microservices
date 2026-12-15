package com.rental.property_service.repository;

import com.rental.property_service.entity.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ListingRepository extends JpaRepository<Listing, UUID> {
}
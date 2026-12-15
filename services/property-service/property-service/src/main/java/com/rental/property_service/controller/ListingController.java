package com.rental.property_service.controller;

import com.rental.property_service.entity.Listing;
import com.rental.property_service.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/listings")
@RequiredArgsConstructor
@Slf4j
public class ListingController {

    private final ListingRepository listingRepository;

    @GetMapping
    public ResponseEntity<List<Listing>> getListings() {
        log.info("Request to get all listings");
        List<Listing> listings = listingRepository.findAll();
        return ResponseEntity.ok(listings);
    }

    @PostMapping
    public ResponseEntity<Listing> createListing(@RequestBody Listing listing) {
        log.info("Request to create listing: {}", listing.getTitle());
        Listing saved = listingRepository.save(listing);
        log.info("Listing created with id: {}", saved.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
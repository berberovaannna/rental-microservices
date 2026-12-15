package com.rental.property_service.controller;

import com.rental.property_service.dto.HoldRequest;
import com.rental.property_service.dto.HoldResponse;
import com.rental.property_service.entity.Listing;
import com.rental.property_service.repository.ListingRepository;
import com.rental.property_service.service.HoldService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/internal/v1/listings")
@RequiredArgsConstructor
@Slf4j
public class InternalListingController {

    private final ListingRepository listingRepository;
    private final HoldService holdService;

    @GetMapping("/{id}/availability")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @PathVariable UUID id,
            @RequestParam String from,
            @RequestParam String to) {

        log.info("Request to check availability for listing {} from {} to {}", id, from, to);

        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        Map<String, Object> response = Map.of(
                "listingId", id,
                "available", true,
                "pricePerNight", listing.getPricePerNight(),
                "totalPrice", listing.getPricePerNight().multiply(BigDecimal.valueOf(3))
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/hold")
    public ResponseEntity<HoldResponse> holdDates(
            @PathVariable UUID id,
            @RequestBody HoldRequest request) {

        log.info("Request to hold dates for listing {}: bookingId={}, from={}, to={}",
                id, request.getBookingId(), request.getFrom(), request.getTo());

        String holdId = holdService.createHold(id, request.getFrom(), request.getTo());

        HoldResponse response = new HoldResponse(holdId, LocalDateTime.now().plusMinutes(15));
        log.info("Dates held successfully. holdId={}, expiresAt={}", response.getHoldId(), response.getExpiresAt());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<Void> releaseDates(
            @PathVariable UUID id,
            @RequestBody Map<String, String> request) {

        String holdId = request.get("holdId");
        log.info("Request to release hold {} for listing {}", holdId, id);

        holdService.releaseHold(holdId);
        return ResponseEntity.noContent().build();
    }
}
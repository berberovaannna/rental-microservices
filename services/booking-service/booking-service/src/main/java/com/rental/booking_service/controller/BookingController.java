package com.rental.booking_service.controller;

import com.rental.booking_service.client.PropertyServiceClient;
import com.rental.booking_service.dto.CreateBookingRequest;
import com.rental.booking_service.entity.Booking;
import com.rental.booking_service.entity.BookingStatus;
import com.rental.booking_service.event.BookingCreatedEvent;
import com.rental.booking_service.kafka.BookingEventProducer;
import com.rental.booking_service.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Slf4j
public class BookingController {

    private final BookingRepository bookingRepository;
    private final PropertyServiceClient propertyServiceClient;
    private final BookingEventProducer eventProducer;

    private final Map<String, Booking> idempotencyCache = new ConcurrentHashMap<>();

    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody CreateBookingRequest request) {

        if (idempotencyKey != null && idempotencyCache.containsKey(idempotencyKey)) {
            log.info("Idempotency key {} already used, returning cached response", idempotencyKey);

            return ResponseEntity.ok(idempotencyCache.get(idempotencyKey));
        }

        log.info("Request to create booking for listing {}", request.getListingId());

        // 2. Проверяем доступность (синхронный вызов property-service)
        boolean available = propertyServiceClient.checkAvailability(
                request.getListingId(), request.getFrom(), request.getTo());

        if (!available) {
            log.warn("Dates are not available for listing {}", request.getListingId());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Booking booking = new Booking();
        booking.setListingId(request.getListingId());
        booking.setGuestFullName(request.getGuest().getFullName());
        booking.setGuestEmail(request.getGuest().getEmail());
        booking.setGuestPhone(request.getGuest().getPhone());
        booking.setFromDate(LocalDateTime.parse(request.getFrom() + "T00:00:00"));
        booking.setToDate(LocalDateTime.parse(request.getTo() + "T00:00:00"));
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        booking.setTotalPrice(BigDecimal.valueOf(13500)); // Условно

        Booking saved = bookingRepository.save(booking);
        log.info("Booking created with id: {}", saved.getId());

        String holdId = propertyServiceClient.holdDates(
                request.getListingId(), saved.getId(), request.getFrom(), request.getTo());

        saved.setHoldId(holdId);
        saved = bookingRepository.save(saved); // пересохраняем

        log.info("Booking {} is waiting for payment. holdId={}", saved.getId(), holdId);

        BookingCreatedEvent event = new BookingCreatedEvent(
                saved.getId(),
                saved.getListingId(),
                saved.getGuestEmail(),
                saved.getTotalPrice(),
                saved.getStatus().name()
        );
        eventProducer.sendBookingCreated(event);

        if (idempotencyKey != null) {
            idempotencyCache.put(idempotencyKey, saved);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBooking(@PathVariable UUID id) {
        log.info("Request to get booking with id: {}", id);
        return bookingRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/test-error")
    public ResponseEntity<Void> testError() {
        throw new RuntimeException("Test error for Problem Details");
    }
}
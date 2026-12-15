package com.rental.booking_service.kafka;

import com.rental.booking_service.client.PropertyServiceClient;
import com.rental.booking_service.entity.Booking;
import com.rental.booking_service.entity.BookingStatus;
import com.rental.booking_service.event.BookingCreatedEvent;
import com.rental.booking_service.event.PaymentEvent;
import com.rental.booking_service.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final BookingRepository bookingRepository;
    private final PropertyServiceClient propertyServiceClient;
    private final BookingEventProducer bookingEventProducer; // Для публикации booking.confirmed

    @KafkaListener(topics = "payment.events", groupId = "booking-group")
    public void consumePaymentEvent(PaymentEvent event) {
        log.info("Received payment event: bookingId={}, status={}", event.getBookingId(), event.getStatus());

        Booking booking = bookingRepository.findById(event.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if ("COMPLETED".equals(event.getStatus())) {

            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
            log.info("Booking {} confirmed", booking.getId());


            BookingCreatedEvent confirmedEvent = new BookingCreatedEvent(
                    booking.getId(),
                    booking.getListingId(),
                    booking.getGuestEmail(),
                    booking.getTotalPrice(),
                    "CONFIRMED"
            );
            bookingEventProducer.sendBookingCreated(confirmedEvent);
            log.info("Sent booking.confirmed event for booking {}", booking.getId());

        } else if ("FAILED".equals(event.getStatus())) {

            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);
            log.info("Booking {} cancelled due to payment failure", booking.getId());

            try {
                propertyServiceClient.releaseDates(booking.getListingId(), booking.getHoldId());
                log.info("Dates released for listing {} (compensation)", booking.getListingId());
            } catch (Exception e) {
                log.error("Failed to release dates: {}", e.getMessage());
            }

            BookingCreatedEvent cancelledEvent = new BookingCreatedEvent(
                    booking.getId(),
                    booking.getListingId(),
                    booking.getGuestEmail(),
                    booking.getTotalPrice(),
                    "CANCELLED"
            );
            bookingEventProducer.sendBookingCreated(cancelledEvent);
            log.info("Sent booking.cancelled event for booking {}", booking.getId());
        }
    }
}
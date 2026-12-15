package com.rental.notification_service.kafka;

import com.rental.notification_service.event.BookingCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class BookingEventConsumer {

    @KafkaListener(topics = "booking.events", groupId = "notification-group")
    public void consumeBookingCreated(BookingCreatedEvent event) {
        log.info("=========================================");
        log.info("ПОЛУЧЕНО СОБЫТИЕ ИЗ KAFKA!");
        log.info("Booking ID: {}", event.getBookingId());
        log.info("Listing ID: {}", event.getListingId());
        log.info("Guest Email: {}", event.getGuestEmail());
        log.info("Total Price: {}", event.getTotalPrice());
        log.info("Status: {}", event.getStatus());
        log.info("Отправка уведомления на email: {}...", event.getGuestEmail());
        log.info("=========================================");
    }
}
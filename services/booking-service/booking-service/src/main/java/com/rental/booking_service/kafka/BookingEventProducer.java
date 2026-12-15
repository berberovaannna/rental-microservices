package com.rental.booking_service.kafka;

import com.rental.booking_service.event.BookingCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "booking.events";

    public void sendBookingCreated(BookingCreatedEvent event) {
        log.info("Sending booking.created event for booking {}", event.getBookingId());

        // Ключ партиционирования — bookingId, чтобы события одной брони шли по порядку
        kafkaTemplate.send(TOPIC, event.getBookingId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Event sent successfully to topic {}: offset={}",
                                TOPIC, result.getRecordMetadata().offset());
                    } else {
                        log.error("Failed to send event: {}", ex.getMessage());
                    }
                });
    }
}
package com.rental.payment_service.kafka;

import com.rental.payment_service.event.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "payment.events";

    public void sendPaymentCompleted(PaymentEvent event) {
        log.info("Sending payment.completed event for booking {}", event.getBookingId());
        kafkaTemplate.send(TOPIC, event.getBookingId().toString(), event);
    }

    public void sendPaymentFailed(PaymentEvent event) {
        log.info("Sending payment.failed event for booking {}", event.getBookingId());
        kafkaTemplate.send(TOPIC, event.getBookingId().toString(), event);
    }
}
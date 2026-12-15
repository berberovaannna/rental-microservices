package com.rental.payment_service.controller;

import com.rental.payment_service.dto.CreatePaymentRequest;
import com.rental.payment_service.entity.Payment;
import com.rental.payment_service.entity.PaymentStatus;
import com.rental.payment_service.event.PaymentEvent;
import com.rental.payment_service.kafka.PaymentEventProducer;
import com.rental.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/internal/v1/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer eventProducer;

    @PostMapping
    public ResponseEntity<Payment> createPayment(@RequestBody CreatePaymentRequest request) {
        log.info("Creating payment for booking {}", request.getBookingId());

        Payment payment = new Payment();
        payment.setBookingId(request.getBookingId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setStatus(PaymentStatus.PENDING);

        payment.setPaymentUrl("https://pay.example.com/" + UUID.randomUUID());

        Payment saved = paymentRepository.save(payment);
        log.info("Payment created with id: {}, url: {}", saved.getId(), saved.getPaymentUrl());

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> paymentWebhook(@RequestBody Map<String, String> payload) {
        String paymentIdStr = payload.get("paymentId");
        String status = payload.get("status"); // "succeeded" или "canceled"

        log.info("Received webhook for payment {}: status={}", paymentIdStr, status);

        UUID paymentId = UUID.fromString(paymentIdStr);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if ("succeeded".equals(status)) {
            payment.setStatus(PaymentStatus.COMPLETED);
            paymentRepository.save(payment);

            PaymentEvent event = new PaymentEvent(
                    payment.getId(), payment.getBookingId(), payment.getAmount(), "COMPLETED");
            eventProducer.sendPaymentCompleted(event);

        } else if ("canceled".equals(status)) {
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            PaymentEvent event = new PaymentEvent(
                    payment.getId(), payment.getBookingId(), payment.getAmount(), "FAILED");
            eventProducer.sendPaymentFailed(event);
        }

        return ResponseEntity.ok().build();
    }
}
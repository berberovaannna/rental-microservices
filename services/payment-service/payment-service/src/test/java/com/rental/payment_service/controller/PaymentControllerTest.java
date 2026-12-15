package com.rental.payment_service.controller;

import com.rental.payment_service.entity.Payment;
import com.rental.payment_service.entity.PaymentStatus;
import com.rental.payment_service.kafka.PaymentEventProducer;
import com.rental.payment_service.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private PaymentEventProducer eventProducer;
    @InjectMocks
    private PaymentController paymentController;

    @Test
    void webhook_shouldMarkPaymentCompleted_whenStatusSucceeded() {
        UUID paymentId = UUID.randomUUID();
        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setBookingId(UUID.randomUUID());
        payment.setAmount(BigDecimal.valueOf(1000));
        payment.setStatus(PaymentStatus.PENDING);

        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));

        Map<String, String> payload = new HashMap<>();
        payload.put("paymentId", paymentId.toString());
        payload.put("status", "succeeded");

        paymentController.paymentWebhook(payload);

        assertEquals(PaymentStatus.COMPLETED, payment.getStatus());
        verify(paymentRepository).save(payment);
        verify(eventProducer).sendPaymentCompleted(any());
    }

    @Test
    void webhook_shouldMarkPaymentFailed_whenStatusCanceled() {
        UUID paymentId = UUID.randomUUID();
        Payment payment = new Payment();
        payment.setId(paymentId);
        payment.setBookingId(UUID.randomUUID());
        payment.setAmount(BigDecimal.valueOf(1000));
        payment.setStatus(PaymentStatus.PENDING);

        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));

        Map<String, String> payload = new HashMap<>();
        payload.put("paymentId", paymentId.toString());
        payload.put("status", "canceled");

        paymentController.paymentWebhook(payload);

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        verify(paymentRepository).save(payment);
        verify(eventProducer).sendPaymentFailed(any());
    }
}
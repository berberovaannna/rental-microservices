package com.rental.payment_service.controller;

import com.rental.payment_service.entity.Payment;
import com.rental.payment_service.entity.PaymentStatus;
import com.rental.payment_service.kafka.PaymentEventProducer;
import com.rental.payment_service.repository.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PaymentRepository paymentRepository;

    @MockitoBean
    private PaymentEventProducer eventProducer;

    @Test
    void webhook_shouldMarkPaymentCompleted() throws Exception {
        // Создаём платёж в БД
        Payment payment = new Payment();
        payment.setBookingId(UUID.randomUUID());
        payment.setAmount(BigDecimal.valueOf(5000));
        payment.setCurrency("RUB");
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentUrl("https://pay.example.com/test");
        payment = paymentRepository.save(payment);

        String body = """
                {
                  "paymentId": "%s",
                  "status": "succeeded"
                }
                """.formatted(payment.getId());

        mockMvc.perform(post("/internal/v1/payments/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        Payment updated = paymentRepository.findById(payment.getId()).orElseThrow();
        assertEquals(PaymentStatus.COMPLETED, updated.getStatus());
    }
}
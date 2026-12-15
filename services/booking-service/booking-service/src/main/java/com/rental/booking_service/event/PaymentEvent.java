package com.rental.booking_service.event;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class PaymentEvent {
    private UUID paymentId;
    private UUID bookingId;
    private BigDecimal amount;
    private String status; // COMPLETED или FAILED
}
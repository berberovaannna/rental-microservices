package com.rental.payment_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
public class PaymentEvent {
    private UUID paymentId;
    private UUID bookingId;
    private BigDecimal amount;
    private String status;
}
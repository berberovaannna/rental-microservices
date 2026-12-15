package com.rental.payment_service.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreatePaymentRequest {
    private UUID bookingId;
    private BigDecimal amount;
    private String currency;
}
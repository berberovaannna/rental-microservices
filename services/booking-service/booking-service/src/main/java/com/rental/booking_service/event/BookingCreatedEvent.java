package com.rental.booking_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingCreatedEvent {
    private UUID bookingId;
    private UUID listingId;
    private String guestEmail;
    private BigDecimal totalPrice;
    private String status; // PENDING_PAYMENT
}
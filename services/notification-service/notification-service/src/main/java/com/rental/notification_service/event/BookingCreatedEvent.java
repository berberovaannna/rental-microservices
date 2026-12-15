package com.rental.notification_service.event;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class BookingCreatedEvent {
    private UUID bookingId;
    private UUID listingId;
    private String guestEmail;
    private BigDecimal totalPrice;
    private String status;
}
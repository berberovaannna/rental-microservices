package com.rental.booking_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "bookings")
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID listingId;
    private String guestFullName;
    private String guestEmail;
    private String guestPhone;
    private String holdId;

    private LocalDateTime fromDate;
    private LocalDateTime toDate;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private BigDecimal totalPrice;
    private String paymentUrl; // Пока не используем, но пусть будет
    private LocalDateTime expiresAt; // Время истечения холда
}
package com.rental.booking_service.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class CreateBookingRequest {
    private UUID listingId;
    private String from; // "2026-11-01"
    private String to;   // "2026-11-04"
    private Integer guests;
    private Guest guest;

    @Data
    public static class Guest {
        private String fullName;
        private String phone;
        private String email;
    }
}
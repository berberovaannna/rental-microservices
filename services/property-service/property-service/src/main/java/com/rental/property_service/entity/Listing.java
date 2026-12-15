package com.rental.property_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "listings")
@Data
public class Listing {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String title;
    private String city;
    private String address;
    private BigDecimal pricePerNight;
    private Integer rooms;

    @Enumerated(EnumType.STRING)
    private ListingStatus status;
}

enum ListingStatus {
    DRAFT, PUBLISHED, BLOCKED
}
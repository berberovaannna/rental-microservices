package com.rental.review_service.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class CreateReviewRequest {
    private UUID bookingId;
    private UUID listingId;
    private Integer rating;
    private String text;
}
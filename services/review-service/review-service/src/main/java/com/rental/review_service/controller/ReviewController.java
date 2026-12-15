package com.rental.review_service.controller;

import com.rental.review_service.dto.CreateReviewRequest;
import com.rental.review_service.entity.Review;
import com.rental.review_service.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Slf4j
public class ReviewController {

    private final ReviewRepository reviewRepository;

    @PostMapping
    public ResponseEntity<Review> createReview(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody CreateReviewRequest request) {

        log.info("Request to create review for booking {}", request.getBookingId());

        Review review = new Review();
        review.setBookingId(request.getBookingId());
        review.setListingId(request.getListingId());
        review.setRating(request.getRating());
        review.setText(request.getText());
        review.setStatus("PUBLISHED");
        review.setCreatedAt(LocalDateTime.now());

        Review saved = reviewRepository.save(review);
        log.info("Review created with id: {}", saved.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Review>> getReviews(@RequestParam UUID listingId) {
        log.info("Request to get reviews for listing {}", listingId);
        return ResponseEntity.ok(reviewRepository.findByListingId(listingId));
    }
}
package com.rental.booking_service.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyServiceClient {

    @Value("${property-service.url}")
    private String propertyServiceUrl;

    private final RestClient restClient = RestClient.create();

    public boolean checkAvailability(UUID listingId, String from, String to) {
        log.info("Checking availability for listing {} from {} to {}", listingId, from, to);

        String url = propertyServiceUrl + "/internal/v1/listings/" + listingId + "/availability?from=" + from + "&to=" + to;

        try {
            Map response = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(Map.class);

            boolean available = (Boolean) response.get("available");
            log.info("Availability check result: {}", available);
            return available;
        } catch (Exception e) {
            log.error("Error calling property-service: {}", e.getMessage());
            throw new RuntimeException("Property service unavailable", e);
        }
    }

    public String holdDates(UUID listingId, UUID bookingId, String from, String to) {
        log.info("Holding dates for listing {}: bookingId={}, from={}, to={}", listingId, bookingId, from, to);

        String url = propertyServiceUrl + "/internal/v1/listings/" + listingId + "/hold";

        Map<String, Object> request = Map.of(
                "bookingId", bookingId,
                "from", from,
                "to", to
        );

        try {
            Map response = restClient.post()
                    .uri(url)
                    .body(request)
                    .retrieve()
                    .body(Map.class);

            String holdId = (String) response.get("holdId");
            log.info("Dates held successfully. holdId={}", holdId);
            return holdId;
        } catch (Exception e) {
            log.error("Error holding dates: {}", e.getMessage());
            throw new RuntimeException("Failed to hold dates", e);
        }
    }

    public void releaseDates(UUID listingId, String holdId) {
        log.info("Releasing hold {} for listing {}", holdId, listingId);

        String url = propertyServiceUrl + "/internal/v1/listings/" + listingId + "/release";

        Map<String, String> request = Map.of("holdId", holdId);

        try {
            restClient.post()
                    .uri(url)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            log.info("Hold released successfully");
        } catch (Exception e) {
            log.error("Error releasing hold: {}", e.getMessage());
        }
    }
}
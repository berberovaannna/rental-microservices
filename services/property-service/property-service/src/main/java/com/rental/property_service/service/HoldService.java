package com.rental.property_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class HoldService {
    private final Map<String, LocalDateTime> activeHolds = new ConcurrentHashMap<>();

    public String createHold(UUID listingId, String from, String to) {
        String holdId = "h-" + UUID.randomUUID().toString();
        activeHolds.put(holdId, LocalDateTime.now().plusMinutes(15));
        log.info("Created hold {} for listing {} from {} to {} (expires at {})",
                holdId, listingId, from, to, activeHolds.get(holdId));
        return holdId;
    }

    public void releaseHold(String holdId) {
        if (activeHolds.remove(holdId) != null) {
            log.info("Released hold {}", holdId);
        } else {
            log.warn("Attempted to release non-existent or expired hold: {}", holdId);
        }
    }

    public boolean isHoldValid(String holdId) {
        LocalDateTime expiry = activeHolds.get(holdId);
        return expiry != null && expiry.isAfter(LocalDateTime.now());
    }
}
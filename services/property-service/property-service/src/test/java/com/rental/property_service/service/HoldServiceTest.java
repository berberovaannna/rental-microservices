package com.rental.property_service.service;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class HoldServiceTest {

    private final HoldService holdService = new HoldService();

    @Test
    void createHold_shouldReturnHoldIdAndMakeItValid() {
        UUID listingId = UUID.randomUUID();
        String holdId = holdService.createHold(listingId, "2027-01-01", "2027-01-05");

        assertNotNull(holdId);
        assertTrue(holdService.isHoldValid(holdId), "Hold should be valid right after creation");
    }

    @Test
    void releaseHold_shouldMakeHoldInvalid() {
        UUID listingId = UUID.randomUUID();
        String holdId = holdService.createHold(listingId, "2027-01-01", "2027-01-05");

        holdService.releaseHold(holdId);

        assertFalse(holdService.isHoldValid(holdId), "Hold should be invalid after release");
    }

    @Test
    void releaseNonExistentHold_shouldNotThrow() {
        assertDoesNotThrow(() -> holdService.releaseHold("non-existent"));
    }
}
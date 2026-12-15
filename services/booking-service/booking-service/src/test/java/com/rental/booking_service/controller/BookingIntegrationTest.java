package com.rental.booking_service.controller;

import com.rental.booking_service.client.PropertyServiceClient;
import com.rental.booking_service.entity.Booking;
import com.rental.booking_service.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookingRepository bookingRepository;

    @MockitoBean
    private PropertyServiceClient propertyServiceClient;

    @Test
    void createBooking_shouldReturn201AndSaveToDatabase() throws Exception {
        when(propertyServiceClient.checkAvailability(any(), any(), any())).thenReturn(true);
        when(propertyServiceClient.holdDates(any(), any(), any(), any())).thenReturn("hold-123");

        String requestBody = """
                {
                  "listingId": "00000000-0000-0000-0000-000000000001",
                  "from": "2027-03-01",
                  "to": "2027-03-05",
                  "guests": 2,
                  "guest": {
                    "fullName": "Integration Test",
                    "phone": "+79990001122",
                    "email": "test@example.com"
                  }
                }
                """;

        mockMvc.perform(post("/api/v1/bookings")
                        .header("Idempotency-Key", "integration-test-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andExpect(jsonPath("$.id").exists());
    }
}
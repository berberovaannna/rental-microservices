package com.rental.booking_service.controller;

import com.rental.booking_service.client.PropertyServiceClient;
import com.rental.booking_service.dto.CreateBookingRequest;
import com.rental.booking_service.entity.Booking;
import com.rental.booking_service.entity.BookingStatus;
import com.rental.booking_service.kafka.BookingEventProducer;
import com.rental.booking_service.repository.BookingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PropertyServiceClient propertyServiceClient;
    @Mock
    private BookingEventProducer eventProducer;
    @InjectMocks
    private BookingController bookingController;

    @Test
    void createBooking_shouldReturnCachedResponse_whenSameIdempotencyKeyUsed() {
        String idempotencyKey = "test-key";
        CreateBookingRequest request = createSampleRequest();

        when(propertyServiceClient.checkAvailability(any(), any(), any())).thenReturn(true);
        when(propertyServiceClient.holdDates(any(), any(), any(), any())).thenReturn("hold-123");

        Booking savedBooking = new Booking();
        savedBooking.setId(UUID.randomUUID());
        savedBooking.setStatus(BookingStatus.PENDING_PAYMENT);
        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);

        ResponseEntity<Booking> response1 = bookingController.createBooking(idempotencyKey, request);
        ResponseEntity<Booking> response2 = bookingController.createBooking(idempotencyKey, request);

        assertEquals(HttpStatus.CREATED, response1.getStatusCode());
        assertEquals(HttpStatus.OK, response2.getStatusCode());
        assertEquals(response1.getBody().getId(), response2.getBody().getId());
        verify(bookingRepository, times(2)).save(any(Booking.class));
    }

    private CreateBookingRequest createSampleRequest() {
        CreateBookingRequest request = new CreateBookingRequest();
        request.setListingId(UUID.randomUUID());
        request.setFrom("2027-01-01");
        request.setTo("2027-01-05");
        request.setGuests(2);
        CreateBookingRequest.Guest guest = new CreateBookingRequest.Guest();
        guest.setFullName("Test User");
        guest.setEmail("test@example.com");
        guest.setPhone("+79990000000");
        request.setGuest(guest);
        return request;
    }
}
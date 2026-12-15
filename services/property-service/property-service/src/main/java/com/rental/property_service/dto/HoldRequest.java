package com.rental.property_service.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class HoldRequest {
    private UUID bookingId;
    private String from;
    private String to;
}
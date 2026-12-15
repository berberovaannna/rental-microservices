package com.rental.property_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class HoldResponse {
    private String holdId;
    private LocalDateTime expiresAt;
}
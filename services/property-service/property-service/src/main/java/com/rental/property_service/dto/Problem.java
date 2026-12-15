package com.rental.property_service.dto;

import lombok.Data;

@Data
public class Problem {
    private String type;
    private String title;
    private int status;
    private String detail;
    private String instance;
}
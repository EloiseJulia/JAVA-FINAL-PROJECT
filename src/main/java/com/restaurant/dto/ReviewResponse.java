package com.restaurant.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReviewResponse {
    private Long id;
    private int rating;
    private String comment;
    private String customerName;
    private LocalDateTime reviewDate;
}
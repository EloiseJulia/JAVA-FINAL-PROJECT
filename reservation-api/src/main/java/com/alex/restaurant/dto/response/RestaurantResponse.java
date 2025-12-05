package com.alex.restaurant.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;  // FIXED: Added for .builder()
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder  // FIXED: Generates .builder() method
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private List<String> tables;  // Simplified list of table summaries
}
package com.alex.restaurant.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;  // FIXED: Added for .builder()
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder  // FIXED: Generates .builder()
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
}
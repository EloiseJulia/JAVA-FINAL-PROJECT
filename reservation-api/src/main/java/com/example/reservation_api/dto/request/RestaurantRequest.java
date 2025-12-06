// src/main/java/com/example/reservation_api/dto/request/RestaurantRequest.java

package com.example.reservation_api.dto.request;

import java.time.LocalTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RestaurantRequest {

    @NotBlank(message = "Restaurant name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    @Pattern(regexp = "^\\+?[0-9. ()-]{7,25}$", message = "Invalid phone format")
    @NotBlank(message = "Phone number is required")
    private String phone;

    @NotNull(message = "Opening time is required")
    private LocalTime openingTime;

    @NotNull(message = "Closing time is required")
    private LocalTime closingTime;

    @Valid 
    @NotNull
    // 修复：将 TableCreationRequest 替换为 TableRequest
    private List<TableRequest> tables; // <<< 修复：使用 TableRequest
}
package com.restaurant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

/**
 * DTO for creating a new restaurant.
 */
@Schema(description = "Request to create a new restaurant")
public class CreateRestaurantRequest {

    @Schema(description = "Restaurant name", example = "Le Gourmet", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Restaurant name is required")
    private String name;

    @Schema(description = "Restaurant address", example = "123 Main Street, Paris")
    private String address;

    @Schema(description = "Phone number", example = "+33-1-23-45-67-89")
    private String phoneNumber;

    @Schema(description = "Opening time (HH:mm:ss)", example = "12:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Opening time is required")
    private LocalTime openingTime;

    @Schema(description = "Closing time (HH:mm:ss)", example = "22:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Closing time is required")
    private LocalTime closingTime;

    public CreateRestaurantRequest() {
    }

    public CreateRestaurantRequest(String name, String address, String phoneNumber,
                                   LocalTime openingTime, LocalTime closingTime) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }
}


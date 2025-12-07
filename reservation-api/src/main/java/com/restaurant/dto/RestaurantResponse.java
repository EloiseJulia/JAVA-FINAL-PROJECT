package com.restaurant.dto;

import com.restaurant.model.Restaurant;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalTime;

/**
 * DTO for restaurant responses.
 * Does not expose internal relationships like tables list.
 */
@Schema(description = "Restaurant information")
public class RestaurantResponse {

    @Schema(description = "Restaurant ID", example = "1")
    private Long id;
    
    @Schema(description = "Restaurant name", example = "Le Gourmet")
    private String name;
    
    @Schema(description = "Restaurant address", example = "123 Main Street, Paris")
    private String address;
    
    @Schema(description = "Phone number", example = "+33-1-23-45-67-89")
    private String phoneNumber;
    
    @Schema(description = "Opening time", example = "12:00:00")
    private LocalTime openingTime;
    
    @Schema(description = "Closing time", example = "22:00:00")
    private LocalTime closingTime;
    
    @Schema(description = "Number of tables", example = "5")
    private int tableCount;
    
    @Schema(description = "Average rating (1-5 stars)", example = "4.5")
    private Double averageRating;

    public RestaurantResponse() {
    }

    public RestaurantResponse(Long id, String name, String address, String phoneNumber,
                              LocalTime openingTime, LocalTime closingTime, int tableCount, Double averageRating) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.tableCount = tableCount;
        this.averageRating = averageRating;
    }

    /**
     * Creates a RestaurantResponse from a Restaurant entity.
     *
     * @param restaurant the restaurant entity
     * @return the restaurant response DTO
     */
    public static RestaurantResponse fromEntity(Restaurant restaurant) {
        return fromEntity(restaurant, null);
    }

    /**
     * Creates a RestaurantResponse from a Restaurant entity with average rating.
     *
     * @param restaurant the restaurant entity
     * @param averageRating the average rating (can be null)
     * @return the restaurant response DTO
     */
    public static RestaurantResponse fromEntity(Restaurant restaurant, Double averageRating) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhoneNumber(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                restaurant.getTables() != null ? restaurant.getTables().size() : 0,
                averageRating
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public int getTableCount() {
        return tableCount;
    }

    public void setTableCount(int tableCount) {
        this.tableCount = tableCount;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }
}


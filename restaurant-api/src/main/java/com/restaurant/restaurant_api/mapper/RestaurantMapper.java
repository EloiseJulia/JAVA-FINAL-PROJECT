package com.restaurant.restaurant_api.mapper;

import com.restaurant.restaurant_api.dto.request.restaurant.CreateRestaurantRequest;
import com.restaurant.restaurant_api.dto.request.restaurant.OperatingHoursRequest;
import com.restaurant.restaurant_api.dto.request.restaurant.UpdateRestaurantRequest;
import com.restaurant.restaurant_api.dto.response.restaurant.OperatingHoursResponse;
import com.restaurant.restaurant_api.dto.response.restaurant.RestaurantResponse;
import com.restaurant.restaurant_api.dto.response.restaurant.RestaurantSummaryResponse;
import com.restaurant.restaurant_api.model.entity.Restaurant;
import com.restaurant.restaurant_api.model.embeddable.OperatingHours;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;

@Component
public class RestaurantMapper {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Convert CreateRestaurantRequest to Restaurant entity
     */
    public Restaurant toEntity(CreateRestaurantRequest request) {
        if (request == null) {
            return null;
        }

        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhoneNumber()); // 注意：setPhone 不是 setPhoneNumber
        restaurant.setEmail(request.getEmail());
        restaurant.setDescription(request.getDescription());
        restaurant.setCuisineType(request.getCuisineType());

        // Convert OperatingHoursRequest to OperatingHours embeddable
        if (request.getOperatingHours() != null) {
            restaurant.setOperatingHours(toOperatingHoursEntity(request.getOperatingHours()));
        }

        restaurant.setCreatedAt(LocalDateTime.now());
        return restaurant;
    }

    /**
     * Convert Restaurant entity to RestaurantResponse
     */
    public RestaurantResponse toResponse(Restaurant restaurant) {
        if (restaurant == null) {
            return null;
        }

        return RestaurantResponse.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .phoneNumber(restaurant.getPhone()) // 注意：getPhone() 不是 getPhoneNumber()
                .email(restaurant.getEmail())
                .description(restaurant.getDescription())
                .cuisineType(restaurant.getCuisineType())
                .operatingHours(toOperatingHoursResponse(restaurant.getOperatingHours()))
                .createdAt(restaurant.getCreatedAt())
                .updatedAt(restaurant.getUpdatedAt())
                .build();
    }

    /**
     * Convert Restaurant entity to RestaurantSummaryResponse (for list views)
     */
    public RestaurantSummaryResponse toSummaryResponse(Restaurant restaurant) {
        if (restaurant == null) {
            return null;
        }

        return RestaurantSummaryResponse.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .phoneNumber(restaurant.getPhone()) // 注意：getPhone()
                .cuisineType(restaurant.getCuisineType())
                .build();
    }

    /**
     * Convert OperatingHoursRequest to OperatingHours embeddable
     */
    private OperatingHours toOperatingHoursEntity(OperatingHoursRequest request) {
        if (request == null) {
            return null;
        }

        OperatingHours operatingHours = new OperatingHours();

        // Convert LocalTime to String for openTime
        if (request.getOpeningTime() != null) {
            operatingHours.setOpenTime(request.getOpeningTime().format(TIME_FORMATTER));
        }

        // Convert LocalTime to String for closeTime
        if (request.getClosingTime() != null) {
            operatingHours.setCloseTime(request.getClosingTime().format(TIME_FORMATTER));
        }

        // Convert Set<String> to comma-separated String for dayOfWeek
        if (request.getDaysOpen() != null && !request.getDaysOpen().isEmpty()) {
            String daysString = String.join(",", request.getDaysOpen());
            operatingHours.setDayOfWeek(daysString);
        }

        return operatingHours;
    }

    /**
     * Convert OperatingHours embeddable to OperatingHoursResponse
     */
    private OperatingHoursResponse toOperatingHoursResponse(OperatingHours operatingHours) {
        if (operatingHours == null) {
            return null;
        }

        OperatingHoursResponse.OperatingHoursResponseBuilder builder = OperatingHoursResponse.builder();

        // Parse String to LocalTime for openingTime
        if (operatingHours.getOpenTime() != null) {
            try {
                LocalTime openingTime = LocalTime.parse(operatingHours.getOpenTime(), TIME_FORMATTER);
                builder.openingTime(openingTime);
            } catch (DateTimeParseException e) {
                // Log error or handle invalid time format
                builder.openingTime(null);
            }
        }

        // Parse String to LocalTime for closingTime
        if (operatingHours.getCloseTime() != null) {
            try {
                LocalTime closingTime = LocalTime.parse(operatingHours.getCloseTime(), TIME_FORMATTER);
                builder.closingTime(closingTime);
            } catch (DateTimeParseException e) {
                // Log error or handle invalid time format
                builder.closingTime(null);
            }
        }

        // Parse comma-separated String to Set<String> for daysOpen
        if (operatingHours.getDayOfWeek() != null) {
            String[] daysArray = operatingHours.getDayOfWeek().split(",");
            Set<String> daysSet = new HashSet<>();
            for (String day : daysArray) {
                daysSet.add(day.trim());
            }
            builder.daysOpen(daysSet);
        } else {
            builder.daysOpen(new HashSet<>());
        }

        return builder.build();
    }

    /**
     * Update existing Restaurant entity with UpdateRestaurantRequest data
     */
    public void updateEntityFromRequest(Restaurant existingRestaurant, UpdateRestaurantRequest request) {
        if (existingRestaurant == null || request == null) {
            return;
        }

        if (request.getName() != null) {
            existingRestaurant.setName(request.getName());
        }
        if (request.getAddress() != null) {
            existingRestaurant.setAddress(request.getAddress());
        }
        if (request.getPhoneNumber() != null) {
            existingRestaurant.setPhone(request.getPhoneNumber()); // 注意：setPhone()
        }
        if (request.getEmail() != null) {
            existingRestaurant.setEmail(request.getEmail());
        }
        if (request.getDescription() != null) {
            existingRestaurant.setDescription(request.getDescription());
        }
        if (request.getCuisineType() != null) {
            existingRestaurant.setCuisineType(request.getCuisineType());
        }
        if (request.getOperatingHours() != null) {
            existingRestaurant.setOperatingHours(toOperatingHoursEntity(request.getOperatingHours()));
        }

        existingRestaurant.setUpdatedAt(LocalDateTime.now());
    }

    /**
     * Helper method to create OperatingHours from components
     */
    public OperatingHours createOperatingHours(LocalTime openingTime, LocalTime closingTime, Set<String> daysOpen) {
        OperatingHours operatingHours = new OperatingHours();

        if (openingTime != null) {
            operatingHours.setOpenTime(openingTime.format(TIME_FORMATTER));
        }

        if (closingTime != null) {
            operatingHours.setCloseTime(closingTime.format(TIME_FORMATTER));
        }

        if (daysOpen != null && !daysOpen.isEmpty()) {
            operatingHours.setDayOfWeek(String.join(",", daysOpen));
        }

        return operatingHours;
    }
}
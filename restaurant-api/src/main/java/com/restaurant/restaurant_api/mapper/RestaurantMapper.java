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
        restaurant.setPhone(request.getPhoneNumber());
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

        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhoneNumber(restaurant.getPhone());
        response.setEmail(restaurant.getEmail());
        response.setDescription(restaurant.getDescription());
        response.setCuisineType(restaurant.getCuisineType());
        response.setOperatingHours(toOperatingHoursResponse(restaurant.getOperatingHours()));
        response.setCreatedAt(restaurant.getCreatedAt());
        response.setUpdatedAt(restaurant.getUpdatedAt());

        return response;
    }

    /**
     * Convert Restaurant entity to RestaurantSummaryResponse (for list views)
     */
    public RestaurantSummaryResponse toSummaryResponse(Restaurant restaurant) {
        if (restaurant == null) {
            return null;
        }

        RestaurantSummaryResponse response = new RestaurantSummaryResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhoneNumber(restaurant.getPhone());
        response.setCuisineType(restaurant.getCuisineType());

        return response;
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

        OperatingHoursResponse response = new OperatingHoursResponse();

        // Parse String to LocalTime for openingTime
        if (operatingHours.getOpenTime() != null) {
            try {
                LocalTime openingTime = LocalTime.parse(operatingHours.getOpenTime(), TIME_FORMATTER);
                response.setOpeningTime(openingTime);
            } catch (DateTimeParseException e) {
                // Log error or handle invalid time format
                response.setOpeningTime(null);
            }
        }

        // Parse String to LocalTime for closingTime
        if (operatingHours.getCloseTime() != null) {
            try {
                LocalTime closingTime = LocalTime.parse(operatingHours.getCloseTime(), TIME_FORMATTER);
                response.setClosingTime(closingTime);
            } catch (DateTimeParseException e) {
                // Log error or handle invalid time format
                response.setClosingTime(null);
            }
        }

        // Parse comma-separated String to Set<String> for daysOpen
        if (operatingHours.getDayOfWeek() != null) {
            String[] daysArray = operatingHours.getDayOfWeek().split(",");
            Set<String> daysSet = new HashSet<>();
            for (String day : daysArray) {
                daysSet.add(day.trim());
            }
            response.setDaysOpen(daysSet);
        } else {
            response.setDaysOpen(new HashSet<>());
        }

        return response;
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
            existingRestaurant.setPhone(request.getPhoneNumber());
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
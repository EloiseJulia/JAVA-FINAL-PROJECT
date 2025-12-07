package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.AvailableTableResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.RestaurantModel;
import com.restaurant.reservation_api.model.TableModel;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;

import jakarta.validation.ValidationException;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, TableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    // View all restaurant
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // View restaurant with ID
    public RestaurantResponse getRestaurantById(Long id) {
        RestaurantModel restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Restaurant not found with id: " + id));
        return toResponse(restaurant);
    }

    // Create new restaurant with tables
    public RestaurantResponse CreateRestaurant(CreateRestaurantRequest request) {
        // Convert Request DTO to Entity
        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setOpenTime(request.getOpenTime());
        restaurant.setCloseTime(request.getCloseTime());

        // Table
        if (request.getTables() != null && !request.getTables().isEmpty()) {
            List<TableModel> tables = request.getTables()
                    .stream()
                    .map(TableRequest -> {
                        TableModel table = new TableModel();
                        table.setTableNumber(TableRequest.getTableNumber());
                        table.setCapacity(TableRequest.getCapacity());
                        table.setRestaurantModel(restaurant); // -> Restaurant
                        return table;
                    })
                    .collect(Collectors.toList());
            restaurant.setTables(tables);
        }

        RestaurantModel saveRestaurant = restaurantRepository.save(restaurant);

        // Conver Entity to Response DTO
        return toResponse(saveRestaurant);
    }

    private RestaurantResponse toResponse(RestaurantModel restaurant) {
        // Convert Request DTO to Entity
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setPhone(restaurant.getPhone());
        response.setOpenTime(restaurant.getOpenTime());
        response.setCloseTime(restaurant.getCloseTime());

        if (restaurant.getTables() != null && !restaurant.getTables().isEmpty()) {
            List<TableResponse> tableResponses = restaurant.getTables()
                    .stream()
                    .map(table -> {
                        TableResponse tableResponse = new TableResponse();
                        tableResponse.setId(table.getId());
                        tableResponse.setTableNumber(table.getTableNumber());
                        tableResponse.setCapacity(table.getCapacity());
                        return tableResponse;
                    })
                    .collect(Collectors.toList());
            response.setTable(tableResponses);
        }
        return response;
    }

    // Check restaurant availability for a specific date
    public List<AvailableTableResponse> getAvailableTables(
            Long restaurantId,
            LocalDate date,
            Integer guestCount) {

        if (date == null) {
            throw new ValidationException("Reservation date is required");
        }

        if (guestCount == null || guestCount <= 0) {
            throw new ValidationException("Guestcount must be positive");
        }

        // Check if reataurant exist
        RestaurantModel restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        // Step 1: Check the restaurant'table which capacity >= guestcount
        List<TableModel> allQualifiedTables = tableRepository
                .findByRestaurantIdAndCapacityGreaterThanEqual(restaurantId, guestCount);
        if (allQualifiedTables.isEmpty()) {
            throw new ValidationException("Table not found with capacity >= " + guestCount);
        }

        // Step 2: Check the restaurant'table which CONFIRMED
        List<Long> bookedTableIds = tableRepository.findBookedTableIdsByRestaurantAndDate(restaurantId, date);

        // Step 3: Convert PENDING DTO to Entity
        return allQualifiedTables.stream()
                .filter(table -> !bookedTableIds.contains(table.getId()))
                .map(table -> {
                    AvailableTableResponse response = new AvailableTableResponse();
                    response.setTableId(table.getId());
                    response.setTableNumber(table.getTableNumber());
                    response.setCapacity(table.getCapacity());
                    response.setRestaurantName(restaurant.getName());
                    return response;
                })
                .collect(Collectors.toList());
    }

}
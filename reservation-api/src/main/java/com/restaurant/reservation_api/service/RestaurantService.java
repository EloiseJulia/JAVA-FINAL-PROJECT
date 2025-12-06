package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.request.AvailableTableResponse;
import com.restaurant.reservation_api.dto.request.RestaurantRequest;
import com.restaurant.reservation_api.dto.request.TableRequest;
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

    public List<RestaurantResponse> getAllRestaurant() {
        return restaurantRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        RestaurantModel restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Restaurant not found with id: " + id));
        return toResponse(restaurant);
    }

    public RestaurantResponse CreateRestaurant(RestaurantRequest request) {
        // Convert Request DTO to Entity
        RestaurantModel restaurant = new RestaurantModel();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setOpenTime(request.getOpenTime());
        restaurant.setCloseTime(request.getCloseTime());

        if (request.getTables() != null && !request.getTables().isEmpty()) {
            List<TableModel> table = request.getTables().stream()
                    .map(TableRequest -> {
                        TableModel table = new TableModel();
                        table.setTableNumber(TableRequest.getTableNumber());
                        table.setCapacity(TableRequest.getCapacity());
                        table.setRestaurantModel(restaurant);
                        return table;
                    })
                    .collect(Collectors.toList());
            restaurant.setTables(table);
        }

        RestaurantModel saveRestaurant = restaurantRepository.save(restaurant);

        return toResponse(saveRestaurant);
    }

    private CreateRestaurantResponse toResponse(RestaurantModel restaurant) {
        CreateRestaurantResponse response = new CreateRestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setOpenTime(restaurant.getOpenTime());
        response.setCloseTime(restaurant.getCloseTime());

        if (restaurant.getTables() != null && !restaurant.getTables().isEmpty()) {
            List<TableResponse> tableResponses = restaurant.getTables().stream()
                    .map(table -> {
                        TableResponse tableResponse = new TableResponse();
                        tableResponse.setId(table.getId());
                        tableResponse.setTableNumber(table.getTableNumber());
                        tableResponse.setCapacity(table.getCapacity());
                        return tableResponse;
                    })
                    .collect(Collectors.toList());
            response.setTable(tableResponse);
        }
        return request;
    }

    public List<AvailableTableResponse> getAvailableTables(
        Long restaurantId,
        LocalDate date,
        Integer guestCount
    ){
        if(date == null){
            throw new ValidationException("not null");
        }
        if(guestCount == null || guestCount <= 0){
            throw new ValidationException("gue");
        }
        RestaurantModel restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(()->new ResourceNotFoundException("not "));
        List<TableModel> allQualifiedTables = tableRepository.findBookedTableIdsByRestaurantAndDate(restaurantId,date);
        return allQualifiedTables.stream()
            .filter(table->!bookedTableIds.contains)
    }

}
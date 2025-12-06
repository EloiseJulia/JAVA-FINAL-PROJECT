package com.restaurant.service;

import com.restaurant.DTO.request.CreateRestaurantRequest;
import com.restaurant.DTO.response.RestaurantResponse;
import com.restaurant.DTO.response.TableSummary;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.entity.Restaurant;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.repo.RestaurantRepo;
import com.restaurant.repo.TableRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepo restaurantRepository;
    private final TableRepo tableRepository;

    public RestaurantService(RestaurantRepo restaurantRepository, TableRepo tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        if (restaurantRepository.findByNameIgnoreCase(request.getName()).isPresent()) {
            throw new ConflictException("Restaurant with name '" + request.getName() + "' already exists");
        }

        Restaurant restaurant = new Restaurant(
                request.getName(),
                request.getAddress(),
                request.getPhone(),
                request.getOpeningTime(),
                request.getClosingTime());

        request.getTables().forEach(tableRequest -> {
            boolean tableNumberExists = restaurant.getTables().stream()
                    .anyMatch(t -> t.getTableNumber().equals(tableRequest.getTableNumber()));

            if (tableNumberExists) {
                throw new ConflictException("Table number '" + tableRequest.getTableNumber() + "' is duplicated");
            }

            RestaurantTable table = new RestaurantTable(
                    tableRequest.getTableNumber(),
                    tableRequest.getCapacity());
            restaurant.addTable(table);
        });

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        return mapToRestaurantResponse(savedRestaurant);
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));
        return mapToRestaurantResponse(restaurant);
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public RestaurantResponse updateRestaurant(Long id, CreateRestaurantRequest request) {
        Restaurant existingRestaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + id));

        if (!existingRestaurant.getName().equalsIgnoreCase(request.getName()) &&
                restaurantRepository.findByNameIgnoreCase(request.getName()).isPresent()) {
            throw new ConflictException("Restaurant with name '" + request.getName() + "' already exists");
        }

        existingRestaurant.setName(request.getName());
        existingRestaurant.setAddress(request.getAddress());
        existingRestaurant.setPhone(request.getPhone());
        existingRestaurant.setOpeningTime(request.getOpeningTime());
        existingRestaurant.setClosingTime(request.getClosingTime());

        existingRestaurant.getTables().clear();
        request.getTables().forEach(tableRequest -> {
            RestaurantTable table = new RestaurantTable(
                    tableRequest.getTableNumber(),
                    tableRequest.getCapacity());
            existingRestaurant.addTable(table);
        });

        Restaurant updatedRestaurant = restaurantRepository.save(existingRestaurant);
        return mapToRestaurantResponse(updatedRestaurant);
    }

    @Transactional
    public void deleteRestaurant(Long id) {
        if (!restaurantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Restaurant not found with ID: " + id);
        }
        restaurantRepository.deleteById(id);
    }

    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        List<TableSummary> tableSummaries = restaurant.getTables().stream()
                .map(table -> new TableSummary(
                        table.getId(),
                        table.getTableNumber(),
                        table.getCapacity()))
                .collect(Collectors.toList());

        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getOpeningTime(),
                restaurant.getClosingTime(),
                tableSummaries);
    }
}
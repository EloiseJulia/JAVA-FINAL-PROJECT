package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.request.CreateTableRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.RestaurantTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.RestaurantTableRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {

    private static final int MAX_TABLES_PER_RESTAURANT = 50;

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;

    public RestaurantService(@NonNull RestaurantRepository restaurantRepository,
                            @NonNull RestaurantTableRepository tableRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }

    @NonNull
    public RestaurantResponse createRestaurant(@NonNull CreateRestaurantRequest request) {
        validateRestaurantRequest(request);
        Restaurant restaurant = buildRestaurant(request);
        Restaurant saved = restaurantRepository.save(restaurant);
        return mapToRestaurantResponse(saved);
    }

    private void validateRestaurantRequest(@NonNull CreateRestaurantRequest request) {
        if (request.getOpeningTime().isAfter(request.getClosingTime())) {
            throw new ValidationException("Opening time must be before closing time");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new ValidationException("Restaurant name is required");
        }
    }

    @NonNull
    private Restaurant buildRestaurant(@NonNull CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        return restaurant;
    }

    @NonNull
    public RestaurantResponse getRestaurantById(@NonNull Long id) {
        Restaurant restaurant = Objects.requireNonNull(findRestaurantById(id));
        return mapToRestaurantResponse(restaurant);
    }

    @NonNull
    public List<RestaurantResponse> getAllRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findAll();
        return Objects.requireNonNull(
                restaurants.stream()
                           .map(this::mapToRestaurantResponse)
                           .collect(Collectors.toList()));
    }

    @NonNull
    public TableResponse addTableToRestaurant(@NonNull CreateTableRequest request) {
        Restaurant restaurant = Objects.requireNonNull(findRestaurantById(Objects.requireNonNull(request.getRestaurantId())));
        validateTableRequest(restaurant, request);
        RestaurantTable table = buildTable(request, restaurant);
        RestaurantTable saved = tableRepository.save(table);
        restaurant.getTables().add(saved);
        return mapToTableResponse(saved);
    }

    private void validateTableRequest(@NonNull Restaurant restaurant, @NonNull CreateTableRequest request) {
        boolean exists = restaurant.getTables().stream()
                                   .anyMatch(t -> t.getTableNumber().equals(request.getTableNumber()));
        if (exists) {
            throw new ValidationException("Table number already exists in this restaurant");
        }
        if (restaurant.getTables().size() >= MAX_TABLES_PER_RESTAURANT) {
            throw new ValidationException("Restaurant has reached maximum table limit");
        }
    }

    @NonNull
    private RestaurantTable buildTable(@NonNull CreateTableRequest request, @NonNull Restaurant restaurant) {
        RestaurantTable table = new RestaurantTable();
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setRestaurant(restaurant);
        return table;
    }

    @NonNull
    public List<TableResponse> getRestaurantTables(@NonNull Long restaurantId) {
        List<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId);
        return Objects.requireNonNull(
                tables.stream()
                      .map(this::mapToTableResponse)
                      .collect(Collectors.toList()));
    }

    @NonNull
    private Restaurant findRestaurantById(@NonNull Long id) {
        return Objects.requireNonNull(
                restaurantRepository.findById(Objects.requireNonNull(id))
                        .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id))
        );
    }

    @NonNull
    private RestaurantResponse mapToRestaurantResponse(@NonNull Restaurant restaurant) {
        List<TableResponse> tableResponses = restaurant.getTables().stream()
                .map(this::mapToTableResponse)
                .collect(Collectors.toList());
        return Objects.requireNonNull(
                RestaurantResponse.builder()
                                  .id(restaurant.getId())
                                  .name(restaurant.getName())
                                  .address(restaurant.getAddress())
                                  .phone(restaurant.getPhone())
                                  .openingTime(restaurant.getOpeningTime())
                                  .closingTime(restaurant.getClosingTime())
                                  .tables(tableResponses)
                                  .build());
    }

    @NonNull
    private TableResponse mapToTableResponse(@NonNull RestaurantTable table) {
        return Objects.requireNonNull(
                TableResponse.builder()
                             .id(table.getId())
                             .tableNumber(table.getTableNumber())
                             .capacity(table.getCapacity())
                             .restaurantName(table.getRestaurant().getName())
                             .build());
    }
}
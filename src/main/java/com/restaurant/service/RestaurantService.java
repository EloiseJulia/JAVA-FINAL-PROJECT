package com.restaurant.service;

import com.restaurant.dto.request.CreateRestaurantRequest;
import com.restaurant.dto.response.RestaurantResponse;
import com.restaurant.dto.response.TableResponse;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.entity.Restaurant;
import com.restaurant.model.entity.DiningTable;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.DiningTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;
    private final ReservationService reservationService;

    @Autowired
    public RestaurantService(RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository,
            ReservationService reservationService) {
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
        this.reservationService = reservationService;
    }

    @Transactional
    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        validateRestaurantUniqueness(request);

        Restaurant restaurant = new Restaurant(
                request.getName(),
                request.getAddress(),
                request.getCity(),
                request.getPhone(),
                request.getEmail(),
                request.getOpeningTime(),
                request.getClosingTime(),
                request.getPriceRange(),
                request.getDescription());

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return mapToRestaurantResponse(savedRestaurant);
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantById(id);
        return mapToRestaurantResponse(restaurant);
    }

    public List<RestaurantResponse> getRestaurantsByCity(String city) {
        return restaurantRepository.findByCity(city)
                .stream()
                .map(this::mapToRestaurantResponse)
                .collect(Collectors.toList());
    }

    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        findRestaurantById(restaurantId);
        return diningTableRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::mapToTableResponse)
                .collect(Collectors.toList());
    }

    public List<TableResponse> getAvailableTables(Long restaurantId, LocalDate date,
            LocalTime startTime, LocalTime endTime,
            Integer guests) {
        findRestaurantById(restaurantId);

        List<DiningTable> availableTables = reservationService.findAvailableTables(
                restaurantId, date, startTime, endTime, guests);

        return availableTables.stream()
                .map(this::mapToTableResponse)
                .collect(Collectors.toList());
    }

    private void validateRestaurantUniqueness(CreateRestaurantRequest request) {
        if (restaurantRepository.existsByPhone(request.getPhone())) {
            throw new ConflictException("A restaurant with this phone number already exists");
        }

        if (request.getEmail() != null && restaurantRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("A restaurant with this email already exists");
        }
    }

    private Restaurant findRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private RestaurantResponse mapToRestaurantResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());
        response.setCity(restaurant.getCity());
        response.setPhone(restaurant.getPhone());
        response.setEmail(restaurant.getEmail());
        response.setOpeningTime(restaurant.getOpeningTime());
        response.setClosingTime(restaurant.getClosingTime());
        response.setPriceRange(restaurant.getPriceRange());
        response.setDescription(restaurant.getDescription());
        return response;
    }

    private TableResponse mapToTableResponse(DiningTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        response.setLocation(table.getLocation());
        response.setRestaurantId(table.getRestaurant().getId());
        return response;
    }
}
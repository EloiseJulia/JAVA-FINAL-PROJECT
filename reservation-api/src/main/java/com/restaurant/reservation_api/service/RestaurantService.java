package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantOpeningHours;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.RestaurantOpeningHoursRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantOpeningHoursRepository openingHoursRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, RestaurantTableRepository tableRepository,
            RestaurantOpeningHoursRepository openingHoursRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.openingHoursRepository = openingHoursRepository;
    }

    @Transactional
    public RestaurantResponse createRestaurant(Restaurant restaurant) {
        Restaurant saved = restaurantRepository.save(restaurant);
        return toDto(saved);
    }

    public Optional<RestaurantResponse> findById(Long id) {
        return restaurantRepository.findById(id).map(this::toDto);
    }

    public List<RestaurantResponse> searchByName(String name) {
        return restaurantRepository.findByNameContainingIgnoreCase(name).stream().map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<RestaurantResponse.TableInfo> listTables(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId).stream()
                .map(t -> new RestaurantResponse.TableInfo(t.getId(), t.getTableNumber(), t.getCapacity()))
                .collect(Collectors.toList());
    }

    @Transactional
    public RestaurantResponse.TableInfo addTable(Long restaurantId, RestaurantTable table) {
        Restaurant r = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));
        table.setRestaurant(r);
        RestaurantTable saved = tableRepository.save(table);
        return new RestaurantResponse.TableInfo(saved.getId(), saved.getTableNumber(), saved.getCapacity());
    }

    @Transactional
    public void deleteRestaurant(Long id) {
        restaurantRepository.deleteById(id);
    }

    private RestaurantResponse toDto(Restaurant r) {
        RestaurantResponse resp = new RestaurantResponse();
        resp.setId(r.getId());
        resp.setName(r.getName());
        resp.setAddress(r.getAddress());
        resp.setPhoneNumber(r.getPhoneNumber());
        resp.setDescription(r.getDescription());
        resp.setCreatedAt(r.getCreatedAt());
        resp.setUpdatedAt(r.getUpdatedAt());

        List<RestaurantResponse.TableInfo> tables = tableRepository.findByRestaurantId(r.getId()).stream()
                .map(t -> new RestaurantResponse.TableInfo(t.getId(), t.getTableNumber(), t.getCapacity()))
                .collect(Collectors.toList());
        resp.setTables(tables);

        List<RestaurantOpeningHours> hours = openingHoursRepository.findByRestaurantId(r.getId());
        List<RestaurantResponse.OpeningHoursInfo> oh = hours.stream()
                .map(h -> new RestaurantResponse.OpeningHoursInfo(h.getDayOfWeek().toString(),
                        h.getOpenTime().toString(), h.getCloseTime().toString(), h.getIsHoliday(), h.getHolidayName()))
                .collect(Collectors.toList());
        resp.setOpeningHours(oh);

        return resp;
    }
}

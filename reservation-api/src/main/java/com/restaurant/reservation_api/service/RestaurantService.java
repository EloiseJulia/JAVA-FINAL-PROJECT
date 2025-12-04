package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.CreateTableRequest;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {
        private final RestaurantRepository restaurantRepository;

        public RestaurantService(RestaurantRepository restaurantRepository) {
                this.restaurantRepository = restaurantRepository;
        }

        public List<Restaurant> findAll() {
                return restaurantRepository.findAll();
        }

        public RestaurantResponse findDetail(Long id) {
                Restaurant restaurant = restaurantRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
                List<TableResponse> tables = restaurant.getTables().stream()
                                .map(t -> new TableResponse(t.getId(), t.getName(), t.getCapacity()))
                                .collect(Collectors.toList());
                return new RestaurantResponse(restaurant.getId(), restaurant.getName(), restaurant.getAddress(),
                                restaurant.getPhone(), restaurant.getOpenTime(),
                                restaurant.getCloseTime(), tables);
        }

        public RestaurantResponse create(CreateRestaurantRequest restaurantRequest) {
                Restaurant restaurant = new Restaurant(restaurantRequest.getName(), restaurantRequest.getAddress(),
                                restaurantRequest.getPhone(),
                                restaurantRequest.getOpenTime(),
                                restaurantRequest.getCloseTime());
                if (restaurantRequest.getTables() != null) {
                        for (CreateTableRequest tableRequest : restaurantRequest.getTables()) {
                                TableEntity tableEntity = new TableEntity(tableRequest.getName(),
                                                tableRequest.getCapacity());
                                restaurant.addTable(tableEntity);
                        }
                }
                Restaurant saved = restaurantRepository.save(restaurant);
                return findDetail(saved.getId());
        }
}
package com.restaurant.reservation_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restaurant.reservation_api.model.RestaurantModel;

@Repository
public interface RestaurantRepository extends JpaRepository<RestaurantModel, Long> {

    Optional<RestaurantModel> findByName(String name);

    List<RestaurantModel> findByAddress(String address);

    List<RestaurantModel> findByPhone(String phone);

    List<RestaurantModel> findByOpenTime(String openTime);

    List<RestaurantModel> findByCloseTime(String closeTime);
}

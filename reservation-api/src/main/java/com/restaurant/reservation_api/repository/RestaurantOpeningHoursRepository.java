package com.restaurant.reservation_api.repository;

import com.restaurant.reservation_api.model.RestaurantOpeningHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantOpeningHoursRepository extends JpaRepository<RestaurantOpeningHours, Long> {

    List<RestaurantOpeningHours> findByRestaurantId(Long restaurantId);

    Optional<RestaurantOpeningHours> findByRestaurantIdAndDayOfWeek(Long restaurantId, DayOfWeek dayOfWeek);

    List<RestaurantOpeningHours> findByRestaurantIdAndIsHolidayTrue(Long restaurantId);

    List<RestaurantOpeningHours> findByHolidayName(String holidayName);
}
package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantTableResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.RoleName;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.security.SecurityUtils;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;
    private final SecurityUtils securityUtils;

    public RestaurantService(RestaurantRepository restaurantRepository, ReservationRepository reservationRepository,
            SecurityUtils securityUtils) {
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
        this.securityUtils = securityUtils;
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    // 获取所有餐厅列表（MANAGER 只能看到自己管理的餐厅，ADMIN 和未登录用户可以看到所有）
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        // MANAGER 只能看到自己管理的餐厅
        if (securityUtils.hasRole(RoleName.MANAGER)) {
            Long managerRestaurantId = securityUtils.getCurrentRestaurantId()
                    .orElseThrow(() -> new AccessDeniedException("Manager is not assigned to a restaurant."));
            return restaurantRepository.findById(managerRestaurantId)
                    .map(restaurant -> List.of(mapEntityToResponse(restaurant)))
                    .orElse(List.of());
        }
        
        // ADMIN 和未登录用户可以看到所有餐厅
        return restaurantRepository.findAll().stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());
    }

    // 获取餐厅详细信息（包括所有桌子）
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantDetails(Long id) {
        Restaurant restaurant = getRestaurantById(id);
        // 权限检查：MANAGER 只能查看自己管理的餐厅
        ensureManagerRestaurantAccess(id);
        return mapEntityToResponse(restaurant);
    }

    // 获取指定餐厅在指定日期和时间段的可用桌子列表
    @Transactional(readOnly = true)
    public List<RestaurantTableResponse> getAvailableTables(Long restaurantId, LocalDate date, LocalTime time) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        // 权限检查：MANAGER 只能查看自己餐厅的桌子
        ensureManagerRestaurantAccess(restaurantId);

        // 计算预订结束时间（默认2小时），遍历所有桌子检查可用性，按容量排序
        LocalTime requestedEndTime = time.plusHours(2);
        return restaurant.getTables().stream()
                .map(table -> mapTableToResponse(table, date, time, requestedEndTime))
                .sorted(Comparator.comparing(RestaurantTableResponse::getCapacity))
                .collect(Collectors.toList());
    }

    private RestaurantTableResponse mapTableToResponse(RestaurantTable table, LocalDate date,
            LocalTime requestedStartTime, LocalTime requestedEndTime) {
        RestaurantTableResponse response = new RestaurantTableResponse();
        response.setId(table.getId());

        response.setTableNumber(table.getTableNumber());

        response.setCapacity(table.getCapacity());

        List<ReservationStatus> activeStatuses = List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);
        List<Reservation> tableReservations = reservationRepository
                .findByTableIdAndDateAndStatusIn(table.getId(), date, activeStatuses);

        boolean isConflicting = isTableConflicting(tableReservations, requestedStartTime, requestedEndTime);

        response.setAvailable(!isConflicting);
        return response;
    }

    private boolean isTableConflicting(List<Reservation> tableReservations, LocalTime requestedStartTime,
            LocalTime requestedEndTime) {
        for (Reservation existingReservation : tableReservations) {
            LocalTime existingStart = existingReservation.getTime();
            LocalTime existingEnd = existingStart.plusHours(2);

            if (existingStart.isBefore(requestedEndTime) && existingEnd.isAfter(requestedStartTime)) {
                return true;
            }
        }
        return false;
    }

    private RestaurantResponse mapEntityToResponse(Restaurant restaurant) {
        RestaurantResponse response = new RestaurantResponse();
        response.setId(restaurant.getId());
        response.setName(restaurant.getName());
        response.setAddress(restaurant.getAddress());

        response.setPhoneNumber(restaurant.getPhoneNumber());

        response.setOpenTime(restaurant.getOpenTime());
        response.setCloseTime(restaurant.getCloseTime());

        List<RestaurantTableResponse> tableResponses = restaurant.getTables().stream()
                .map(this::mapTableToSimpleResponse)
                .collect(Collectors.toList());
        response.setTables(tableResponses);

        return response;
    }

    private RestaurantTableResponse mapTableToSimpleResponse(RestaurantTable table) {
        RestaurantTableResponse response = new RestaurantTableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        response.setAvailable(true);
        return response;
    }

    private void ensureManagerRestaurantAccess(Long restaurantId) {
        if (securityUtils.hasRole(RoleName.MANAGER)) {
            Long managerRestaurantId = securityUtils.getCurrentRestaurantId()
                    .orElseThrow(() -> new AccessDeniedException("Manager is not assigned to a restaurant."));
            if (!restaurantId.equals(managerRestaurantId)) {
                throw new AccessDeniedException("Manager can only access their assigned restaurant.");
            }
        }
    }
}
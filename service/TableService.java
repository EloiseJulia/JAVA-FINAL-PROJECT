package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateTableRequest;
import com.restaurant.reservationapi.dto.response.TableResponse;

import java.util.List;

public interface TableService {

    List<TableResponse> getTablesForRestaurant(Long restaurantId);

    TableResponse createTable(Long restaurantId, CreateTableRequest request);
}

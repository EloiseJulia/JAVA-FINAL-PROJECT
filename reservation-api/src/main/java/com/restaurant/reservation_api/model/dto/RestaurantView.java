package com.restaurant.reservation_api.model.dto;

import java.util.List;

public record RestaurantView(Long id, String name, String address, String phone, String description, List<DiningTableView> tables) {
	//  restaurant DTO
}

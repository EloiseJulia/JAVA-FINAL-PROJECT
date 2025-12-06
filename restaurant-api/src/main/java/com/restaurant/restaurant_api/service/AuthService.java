package com.restaurant.restaurant_api.service;

import com.restaurant.restaurant_api.model.entity.Customer;

public interface AuthService {

    Customer authenticate(String email, String password);

    String generateToken(Customer user);

    boolean validateToken(String token);

}

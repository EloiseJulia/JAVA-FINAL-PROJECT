package com.alex.restaurant.service;

import com.alex.restaurant.entity.Reservation;  // If using Reservation, keep; else remove
import com.alex.restaurant.repository.ReservationRepository;  // Note: Repo is for Reservation, adjust if needed
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RestaurantService {  // Changed class name to match file: RestaurantService
    @Autowired
    private ReservationRepository repository;  // If this is for Restaurant, change to RestaurantRepository later

    public List<Reservation> getAll() {  // Placeholder; adjust return type if needed
        return repository.findAll();
    }
}
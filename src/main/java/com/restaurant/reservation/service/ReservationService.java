package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.request.CreateReservationRequest;
import com.restaurant.reservation.dto.response.ReservationResponse;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.model.Customer;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.model.RestaurantTable;
import com.restaurant.reservation.repository.CustomerRepository;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantTableRepository tableRepository;

    public ReservationService(ReservationRepository reservationRepository, 
                            CustomerRepository customerRepository, 
                            RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // 1. Fetch dependencies
        Customer customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));
        
        RestaurantTable table = tableRepository.findById(request.getTableId())
            .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + request.getTableId()));

        // TODO: Task 13 - Availability Checks
        // - Check capacity
        // - Check restaurant opening hours
        // - Check for double booking

        // 2. Create and save
        Reservation reservation = new Reservation(
            request.getReservationDateTime(),
            request.getGuestCount(),
            customer,
            table
        );

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(savedReservation);
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        return mapToReservationResponse(reservation);
    }

    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDateTime(reservation.getReservationDateTime());
        response.setGuestCount(reservation.getGuestCount());
        response.setStatus(reservation.getStatus());
        response.setCustomerName(reservation.getCustomer().getFirstName() + " " + reservation.getCustomer().getLastName());
        response.setRestaurantName(reservation.getTable().getRestaurant().getName());
        response.setTableNumber(reservation.getTable().getTableNumber());
        return response;
    }
}


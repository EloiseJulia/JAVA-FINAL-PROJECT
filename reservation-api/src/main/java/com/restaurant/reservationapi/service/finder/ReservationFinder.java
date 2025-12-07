package com.restaurant.reservationapi.service.finder;

import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.DiningTable;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.TableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReservationFinder {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;

    public Reservation findReservationById(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found, ID: " + reservationId));
    }

    public Customer findCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found, ID: " + customerId));
    }

    public DiningTable findTableById(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found, ID: " + tableId));
    }
}
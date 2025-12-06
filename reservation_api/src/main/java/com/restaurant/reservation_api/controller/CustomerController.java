package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.dto.CustomerResponseDTO;
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.service.CustomerService;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final ReservationService reservationService;

    public CustomerController(CustomerService customerService, ReservationService reservationService) {
        this.customerService = customerService;
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<Customer> registerCustomer(@Valid @RequestBody Customer customer) {
        Customer newCustomer = customerService.registerCustomer(customer);
        return new ResponseEntity<>(newCustomer, HttpStatus.CREATED);
    }

// CustomerController.java

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomer(@PathVariable Long id) {
        Customer customer = customerService.getCustomerById(id);
        // 转换 Entity -> DTO
        return ResponseEntity.ok(new CustomerResponseDTO(customer)); 
    }

    // 获取客户的历史预订
    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<Reservation>> getCustomerReservations(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getCustomerReservations(id));
    }
}
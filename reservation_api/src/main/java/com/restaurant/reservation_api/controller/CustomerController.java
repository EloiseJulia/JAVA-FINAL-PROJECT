package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.model.dto.CustomerResponseDTO;
import com.restaurant.reservation_api.model.dto.ReservationResponseDTO; // 👈 导入这个
import com.restaurant.reservation_api.model.entity.Customer;
import com.restaurant.reservation_api.model.entity.Reservation;
import com.restaurant.reservation_api.service.CustomerService;
import com.restaurant.reservation_api.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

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
    public ResponseEntity<CustomerResponseDTO> registerCustomer(@Valid @RequestBody Customer customer) {
        Customer newCustomer = customerService.registerCustomer(customer);
        CustomerResponseDTO responseDTO = new CustomerResponseDTO(newCustomer);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomer(@PathVariable Long id) {
        Customer customer = customerService.getCustomerById(id);
        return ResponseEntity.ok(new CustomerResponseDTO(customer));
    }

    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<ReservationResponseDTO>> getCustomerReservations(@PathVariable Long id) {
        List<Reservation> reservations = reservationService.getCustomerReservations(id);
        List<ReservationResponseDTO> dtos = reservations.stream()
                .map(ReservationResponseDTO::new)
                .collect(Collectors.toList());
                
        return ResponseEntity.ok(dtos);
    }
}
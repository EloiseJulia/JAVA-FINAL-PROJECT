package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerController(CustomerService customerService, CustomerRepository customerRepository,
            ReservationRepository reservationRepository) {
        this.customerService = customerService;
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * 接受 JSON 请求体，兼容 api-tests.http 中的注册请求
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Customer> register(@Valid @RequestBody RegisterCustomerRequest req) {
        return ResponseEntity.ok(customerService.register(req.getName(), req.getEmail(), req.getPhone()));
    }

    // 兼容脚本：GET /api/customers/{id}/reservations
    @GetMapping("/{id}/reservations")
    public ResponseEntity<List<Reservation>> history(@PathVariable Long id) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return ResponseEntity.ok(reservationRepository.findByCustomerOrderByReservationTimeDesc(c));
    }

    public static class RegisterCustomerRequest {
        @jakarta.validation.constraints.NotBlank
        private String name;
        @jakarta.validation.constraints.Email
        private String email;
        private String phone;

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getPhone() {
            return phone;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
    }
}

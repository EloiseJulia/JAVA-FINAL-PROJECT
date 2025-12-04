package com.restaurant.reservation_api.web;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.restaurant.reservation_api.domain.Reservation;
import com.restaurant.reservation_api.model.dto.CreateCustomerRequest;
import com.restaurant.reservation_api.model.dto.CustomerView;
import com.restaurant.reservation_api.model.dto.ReservationView;
import com.restaurant.reservation_api.model.mapper.CustomerMapper;
import com.restaurant.reservation_api.model.mapper.ReservationMapper;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
//  customer endpoints
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerController(CustomerRepository customerRepository, ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    @PostMapping
    public ResponseEntity<CustomerView> create(@Valid @RequestBody CreateCustomerRequest req) {
        var existing = customerRepository.findByEmail(req.email());
        if (existing.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        var entity = CustomerMapper.toEntity(req);
        var saved = customerRepository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(CustomerMapper.toView(saved));
    }

    @GetMapping("/{id}")
    public CustomerView get(@PathVariable Long id) {
        var c = customerRepository.findById(id)
                .orElseThrow(() -> new com.restaurant.reservation_api.exception.ResourceNotFoundException("Customer not found"));
        return CustomerMapper.toView(c);
    }

    @GetMapping("/{id}/reservations")
    public List<ReservationView> reservations(@PathVariable Long id) {
        List<Reservation> list = reservationRepository.findByCustomerId(id);
        return list.stream().map(ReservationMapper::toView).collect(Collectors.toList());
    }
}

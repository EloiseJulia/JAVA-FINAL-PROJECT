package com.restaurant.reservation_api.controller;

import com.restaurant.reservation_api.dto.request.RegisterCustomerRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final ReservationRepository reservationRepository;

    public CustomerController(CustomerService customerService, ReservationRepository reservationRepository) {
        this.customerService = customerService;
        this.reservationRepository = reservationRepository;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> register(@Valid @RequestBody RegisterCustomerRequest req) {
        Customer c = customerService.register(req);
        return ResponseEntity.status(201).body(toResponse(c));
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) {
        return toResponse(customerService.getById(id));
    }

    @GetMapping("/{id}/reservations")
    public List<ReservationResponse> history(@PathVariable Long id) {
        Customer c = customerService.getById(id);
        List<Reservation> list = reservationRepository.findByCustomerOrderByReservationTimeDesc(c);
        return list.stream().map(this::toReservationResponse).collect(Collectors.toList());
    }

    private CustomerResponse toResponse(Customer c) {
        CustomerResponse resp = new CustomerResponse();
        resp.setId(c.getId());
        resp.setName(c.getName());
        resp.setEmail(c.getEmail());
        return resp;
    }

    private ReservationResponse toReservationResponse(Reservation r) {
        ReservationResponse resp = new ReservationResponse();
        resp.setId(r.getId());
        resp.setTableId(r.getTable().getId());
        resp.setCustomerId(r.getCustomer().getId());
        resp.setReservationTime(r.getReservationTime());
        resp.setGuests(r.getGuests());
        resp.setStatus(r.getStatus());
        return resp;
    }
}

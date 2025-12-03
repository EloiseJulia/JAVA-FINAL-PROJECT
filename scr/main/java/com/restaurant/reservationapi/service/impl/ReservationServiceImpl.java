package com.restaurant.reservationapi.service.impl;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.exception.BusinessException;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.repository.RestaurantRepository;
import com.restaurant.reservationapi.repository.RestaurantTableRepository;
import com.restaurant.reservationapi.service.ReservationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                  RestaurantRepository restaurantRepository,
                                  RestaurantTableRepository tableRepository,
                                  CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public ReservationResponse createReservation(CreateReservationRequest request) {
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new BusinessException("Restaurant not found"));

        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new BusinessException("Table not found"));

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new BusinessException("Customer not found"));

        LocalDate date = request.getDate();
        LocalTime time = request.getTime();

        validateBusinessRules(restaurant, table, date, time, request.getGuests());

        Reservation reservation = new Reservation();
        reservation.setRestaurant(restaurant);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setDate(date);
        reservation.setTime(time);
        reservation.setGuests(request.getGuests());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    @Override
    public ReservationResponse getReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Reservation not found"));
        return toResponse(reservation);
    }

    @Override
    public List<ReservationResponse> getReservationsForCustomer(Long customerId) {
        return reservationRepository.findByCustomerId(customerId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel a completed reservation");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    private void validateBusinessRules(Restaurant restaurant,
                                       RestaurantTable table,
                                       LocalDate date,
                                       LocalTime time,
                                       int guests) {

        if (date.isBefore(LocalDate.now())) {
            throw new BusinessException("Cannot book in the past");
        }

        if (time.isBefore(restaurant.getOpeningTime())
                || time.isAfter(restaurant.getClosingTime())) {
            throw new BusinessException("Reservation outside opening hours");
        }

        if (guests > table.getCapacity()) {
            throw new BusinessException("Guests exceed table capacity");
        }

        boolean exists = reservationRepository
                .existsByTableIdAndDateAndTime(table.getId(), date, time);

        if (exists) {
            throw new BusinessException("Table already booked at this time");
        }
    }

    private ReservationResponse toResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setRestaurantId(reservation.getRestaurant().getId());
        response.setTableId(reservation.getTable().getId());
        response.setCustomerId(reservation.getCustomer().getId());
        response.setDate(reservation.getDate());
        response.setTime(reservation.getTime());
        response.setGuests(reservation.getGuests());
        response.setStatus(reservation.getStatus());
        return response;
    }
}

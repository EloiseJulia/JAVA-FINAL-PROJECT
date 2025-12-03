package com.restaurant.reservation_api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.AddReservationRequest;
import com.restaurant.reservation_api.dto.ReservationResponse;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ReservationService {
        private final RestaurantRepository restaurantRepository;
        private final ReservationRepository reservationRepository;
        private final DiningTableRepository diningTableRepository;
        private final CustomerRepository customerRepository;

        public ReservationService(RestaurantRepository restaurantRepository,
                        ReservationRepository reservationRepository,
                        DiningTableRepository diningTableRepository,
                        CustomerRepository customerRepository) {
                this.restaurantRepository = restaurantRepository;
                this.reservationRepository = reservationRepository;
                this.diningTableRepository = diningTableRepository;
                this.customerRepository = customerRepository;
        }

        public ReservationResponse addReservation(AddReservationRequest req) {
                Restaurant restaurant = restaurantRepository.findById(req.getRestaurant_id())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Restaurant not found with id: " + req.getRestaurant_id()));

                DiningTable diningTable = diningTableRepository.findById(req.getTable_id())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Table not found with id: " + req.getTable_id()));

                Customer customer = customerRepository.findById(req.getCustomer_id())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Customer not found with id: " + req.getTable_id()));

                Reservation r = buildReservation(restaurant, diningTable, customer, req);
                Reservation savedR = reservationRepository.save(r);
                return convertToResponse(savedR);
        }

        public ReservationResponse cancelReservation(Long id) {
                Reservation reservation = reservationRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Restaurant not found with id: " + id));

                reservation.setStatus("CANCELLED");
                return convertToResponse(reservation);
        }

        public List<ReservationResponse> getCustomerReservationHistory(Long customer_id) {
                List<Reservation> reservations = reservationRepository.findByCustomerId(customer_id);
                return reservations.stream()
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        public List<ReservationResponse> getAllReservations() {
                return reservationRepository.findAll()
                                .stream()
                                .map(this::convertToResponse)
                                .collect(Collectors.toList());
        }

        public ReservationResponse getDetail(Long id) {
                Reservation reservation = reservationRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Reservation not found with id: " + id));
                return convertToResponse(reservation);
        }

        private Reservation buildReservation(Restaurant restaurant, DiningTable diningTable, Customer customer,
                        AddReservationRequest req) {
                Reservation r = new Reservation();
                r.setCreatedAt(LocalDateTime.now());
                r.setReservedDate(req.getReservedDate());
                r.setReservedTime(req.getReservedTime());

                r.setCustomer(customer);
                r.setRestaurant(restaurant);
                r.setTable(diningTable);

                r.setDurationMinutes(req.getDurationMinutes());
                r.setNumberOfGuests(req.getNumberOfGuests());
                r.setStatus(req.getStatus());

                return r;
        }

        private ReservationResponse convertToResponse(Reservation reservation) {
                return new ReservationResponse(
                                reservation.getId(),
                                reservation.getCreatedAt(),
                                reservation.getReservedDate(),
                                reservation.getReservedTime(),
                                reservation.getDurationMinutes(),
                                reservation.getNumberOfGuests(),
                                reservation.getStatus());
        }
}

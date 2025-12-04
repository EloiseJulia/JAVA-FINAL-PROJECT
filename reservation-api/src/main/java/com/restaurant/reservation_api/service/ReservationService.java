package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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

import jakarta.persistence.EntityNotFoundException;

@Service
public class ReservationService {
        private final ReservationRepository reservationRepository;
        private final DiningTableRepository diningTableRepository;
        private final CustomerRepository customerRepository;

        public ReservationService(ReservationRepository reservationRepository,
                        DiningTableRepository diningTableRepository,
                        CustomerRepository customerRepository) {
                this.reservationRepository = reservationRepository;
                this.diningTableRepository = diningTableRepository;
                this.customerRepository = customerRepository;
        }

        public ReservationResponse addReservation(AddReservationRequest req) {
                DiningTable diningTable = diningTableRepository
                                .findByRestaurantIdAndId(req.getRestaurant_id(), req.getTable_id())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Table " + req.getTable_id() + " not found in restaurant "
                                                                + req.getRestaurant_id()));

                Customer customer = customerRepository.findById(req.getCustomer_id())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Customer not found with id: " + req.getCustomer_id()));

                validateReservationRules(diningTable, req);

                Reservation r = buildReservation(diningTable.getRestaurant(), diningTable, customer, req);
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

        private void validateReservationRules(DiningTable table, AddReservationRequest req) {
                // Check capacity conflict
                if (req.getNumberOfGuests() > table.getCapacity()) {
                        throw new EntityNotFoundException("Table capacity exceeded: max %d but requested %d"
                                        .formatted(table.getCapacity(), req.getNumberOfGuests()));
                }
                // Check business hours conflict
                validateBusinessHours(table.getRestaurant(), req.getReservedTime(), req.getDurationMinutes());
                // Check time slot conflict
                checkNoOverlap(table.getId(), req.getReservedDate(), req.getReservedTime(), req.getDurationMinutes());
        }

        private void validateBusinessHours(Restaurant restaurant,
                        LocalTime startTime,
                        int durationMinutes) {
                LocalTime endTime = startTime.plusMinutes(durationMinutes);
                LocalTime open = restaurant.getOpeningTime();
                LocalTime close = restaurant.getClosingTime();

                if (startTime.isBefore(open) || endTime.isAfter(close)) {
                        throw new EntityNotFoundException(
                                        String.format("Reservation must be within business hours %s - %s (chosen: %s - %s)",
                                                        open, close, startTime, endTime));
                }
        }

        private void checkNoOverlap(Long tableId,
                        LocalDate date,
                        LocalTime startTime,
                        int durationMinutes) {
                LocalDateTime newStart = date.atTime(startTime);
                LocalDateTime newEnd = newStart.plusMinutes(durationMinutes);

                boolean occupied = reservationRepository
                                .findByTableIdAndReservedDateAndStatus(tableId, date, "CONFIRMED")
                                .stream()
                                .anyMatch(r -> {
                                        LocalDateTime existStart = r.getReservedDate().atTime(r.getReservedTime());
                                        LocalDateTime existEnd = existStart.plusMinutes(r.getDurationMinutes());
                                        return newStart.isBefore(existEnd) && newEnd.isAfter(existStart);
                                });

                if (occupied) {
                        throw new EntityNotFoundException("The selected time slot is already occupied");
                }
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

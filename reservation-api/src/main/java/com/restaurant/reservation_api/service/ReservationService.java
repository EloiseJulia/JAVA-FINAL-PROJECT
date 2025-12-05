package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.AddReservationRequest;
import com.restaurant.reservation_api.dto.ReservationResponse;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.utils.TimeRangeUtil;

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

                checkFutureDateTime(req);
                checkCapacity(diningTable, req);
                checkWithinBusinessHours(diningTable.getRestaurant(), req);
                checkNoOverlap(diningTable.getId(), req);

                Reservation r = buildReservation(diningTable.getRestaurant(), diningTable, customer, req);
                Reservation savedR = reservationRepository.save(r);
                return convertToResponse(savedR);
        }

        public ReservationResponse cancelReservation(Long id) {
                Reservation reservation = reservationRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Restaurant not found with id: " + id));

                if (!List.of("CONFIRMED", "PENDING").contains(reservation.getStatus())) {
                        throw new BusinessException("Only CONFIRMED or PENDING reservations can be cancelled");
                }
                reservation.setStatus("CANCELLED");
                reservation = reservationRepository.save(reservation);
                return convertToResponse(reservation);
        }

        public List<ReservationResponse> getCustomerReservationHistory(Long customer_id) {
                List<Reservation> reservations = reservationRepository.findByCustomerId(customer_id);
                return reservations.stream()
                                .map(this::convertToResponse)
                                .toList();
        }

        public List<ReservationResponse> getAllReservations() {
                return reservationRepository.findAll()
                                .stream()
                                .map(this::convertToResponse)
                                .toList();
        }

        public ReservationResponse getDetail(Long id) {
                Reservation reservation = reservationRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Reservation not found with id: " + id));
                return convertToResponse(reservation);
        }

        private void checkFutureDateTime(AddReservationRequest req) {
                LocalDate today = LocalDate.now();
                LocalTime now = LocalTime.now();

                boolean inPast = req.getReservedDate().isBefore(today) ||
                                (req.getReservedDate().isEqual(today) &&
                                                req.getReservedTime().isBefore(now));

                if (inPast) {
                        throw new BusinessException("Reservation date and time must be in the future");
                }
        }

        private void checkCapacity(DiningTable table, AddReservationRequest req) {
                if (req.getNumberOfGuests() > table.getCapacity()) {
                        throw new BusinessException(
                                        "Table capacity exceeded: max %d but requested %d"
                                                        .formatted(table.getCapacity(), req.getNumberOfGuests()));
                }
        }

        private void checkWithinBusinessHours(Restaurant restaurant, AddReservationRequest req) {
                LocalTime open = restaurant.getOpeningTime();
                LocalTime close = restaurant.getClosingTime();
                LocalTime start = req.getReservedTime();
                LocalTime end = start.plusMinutes(req.getDurationMinutes());

                if (!TimeRangeUtil.isFullyWithin(start, end, open, close)) {
                        throw new BusinessException(
                                        "Restaurant is open from %s to %s, but your reservation (%s - %s) falls outside these hours."
                                                        .formatted(open, close, start, end));
                }
        }

        private void checkNoOverlap(Long tableId, AddReservationRequest req) {
                LocalDateTime newStart = req.getReservedDate().atTime(req.getReservedTime());
                LocalDateTime newEnd = newStart.plusMinutes(req.getDurationMinutes());

                boolean occupied = reservationRepository
                                .findByTableIdAndReservedDateAndStatus(tableId, req.getReservedDate(), "CONFIRMED")
                                .stream()
                                .anyMatch(r -> {
                                        LocalDateTime existStart = r.getReservedDate().atTime(r.getReservedTime());
                                        LocalDateTime existEnd = existStart.plusMinutes(r.getDurationMinutes());
                                        return newStart.isBefore(existEnd) && newEnd.isAfter(existStart);
                                });

                if (occupied) {
                        throw new BusinessException(
                                        "Table %d is already occupied between %s and %s."
                                                        .formatted(tableId, req.getReservedTime(),
                                                                        newEnd.toLocalTime()));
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

package com.restaurant.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.request.UpdateReservationRequest;
import com.restaurant.exception.CustomerNotFoundException;
import com.restaurant.exception.InvalidReservationException;
import com.restaurant.exception.ReservationConflictException;
import com.restaurant.exception.ReservationNotFoundException;
import com.restaurant.exception.TableNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.RestaurantTable;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;

@Service
public class ReservationService {
    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;

    public Reservation createReservation(CreateReservationRequest request) {
        if (request.getNumberOfGuests() <= 0) {
            throw new InvalidReservationException("Invalid number of guests");
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException());
        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new TableNotFoundException());

        if (request.getReservationDate().isBefore(LocalDate.now())) {
            throw new InvalidReservationException("Cannot book for past dates");
        }

        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new InvalidReservationException("Number of guests exceeds table capacity");
        }

        if (table.getRestaurant() != null) {
            LocalTime openingTime = table.getRestaurant().getOpeningTime();
            LocalTime closingTime = table.getRestaurant().getClosingTime();

            if (request.getStartTime().isBefore(openingTime) || request.getEndTime().isAfter(closingTime)) {
                throw new InvalidReservationException("Reservation time is outside restaurant operating hours");
            }
        }

        List<Reservation> existingReservations = reservationRepository
                .findByRestaurantTableIdAndReservationDate(request.getTableId(), request.getReservationDate());

        for (Reservation existing : existingReservations) {
            if (!(request.getEndTime().isBefore(existing.getStartTime()) ||
                    request.getStartTime().isAfter(existing.getEndTime()))) {
                throw new ReservationConflictException("Table is already booked for this time slot");
            }
        }

        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.getReservationDate());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(customer);
        reservation.setRestaurantTable(table);

        LocalDateTime now = LocalDateTime.now();
        reservation.setCreatedAt(now);
        reservation.setUpdatedAt(now);

        return reservationRepository.save(reservation);
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ReservationNotFoundException());
    }

    public List<Reservation> getReservationsByCustomerId(Long customerId) {
        return reservationRepository.findByCustomerId(customerId);
    }

    public Reservation cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);

        if (reservation.getStatus() != ReservationStatus.PENDING &&
                reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new InvalidReservationException("Can only cancel PENDING or CONFIRMED reservations");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    public Reservation updateReservation(Long id, UpdateReservationRequest request) {
        Reservation reservation = getReservationById(id);

        // Check if customer exists
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException());

        // Check if table exists
        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new TableNotFoundException());

        // Validate number of guests
        if (request.getNumberOfGuests() <= 0) {
            throw new InvalidReservationException("Invalid number of guests");
        }

        // Check if reservation date is in the past
        if (request.getReservationDate().isBefore(LocalDate.now())) {
            throw new InvalidReservationException("Cannot book for past dates");
        }

        // Check capacity
        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new InvalidReservationException("Number of guests exceeds table capacity");
        }

        // Check restaurant operating hours
        if (table.getRestaurant() != null) {
            LocalTime openingTime = table.getRestaurant().getOpeningTime();
            LocalTime closingTime = table.getRestaurant().getClosingTime();

            if (request.getStartTime().isBefore(openingTime) || request.getEndTime().isAfter(closingTime)) {
                throw new InvalidReservationException("Reservation time is outside restaurant operating hours");
            }
        }

        // Check for conflicts with existing reservations
        List<Reservation> existingReservations = reservationRepository
                .findByRestaurantTableIdAndReservationDate(request.getTableId(), request.getReservationDate());

        for (Reservation existing : existingReservations) {
            // Skip checking against itself
            if (existing.getId().equals(id)) {
                continue;
            }
            
            if (!(request.getEndTime().isBefore(existing.getStartTime()) ||
                    request.getStartTime().isAfter(existing.getEndTime()))) {
                throw new ReservationConflictException("Table is already booked for this time slot");
            }
        }

        // Update reservation
        reservation.setReservationDate(request.getReservationDate());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setCustomer(customer);
        reservation.setRestaurantTable(table);

        return reservationRepository.save(reservation);
    }
}
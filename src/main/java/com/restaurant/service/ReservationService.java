package com.restaurant.service;

import com.restaurant.model.*;
import com.restaurant.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final AvailabilityService availabilityService;

    public ReservationService(ReservationRepository reservationRepository,
            TableRepository tableRepository,
            CustomerRepository customerRepository,
            AvailabilityService availabilityService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.availabilityService = availabilityService;
    }

    public Reservation createReservation(Long customerId, Long tableId,
            LocalDateTime dateTime, int numberOfGuests) {
        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book in the past");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new IllegalArgumentException("Table not found"));

        if (numberOfGuests > table.getCapacity()) {
            throw new IllegalArgumentException("Number of guests exceeds table capacity");
        }

        if (!availabilityService.isTableAvailable(tableId, dateTime, 120)) {
            throw new IllegalStateException("Table is already booked for this time slot");
        }

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDateTime(dateTime);
        reservation.setNumberOfGuests(numberOfGuests);
        reservation.setStatus(Reservation.ReservationStatus.PENDING);

        return reservationRepository.save(reservation);
    }

    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));
    }

    public void cancel(Long id) {
        Reservation reservation = findById(id);
        if (reservation.getStatus() == Reservation.ReservationStatus.CANCELLED ||
                reservation.getStatus() == Reservation.ReservationStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a reservation that is already " + reservation.getStatus());
        }
        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }
}
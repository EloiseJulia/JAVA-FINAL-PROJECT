package com.restaurant.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.restaurant.exception.BadRequestException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Customer;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantRepository;
import com.restaurant.repository.TableRepository;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public Reservation createReservation(Long customerId,
                                         Long tableId,
                                         LocalDateTime reservationTime,
                                         int guests) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        Restaurant restaurant = table.getRestaurant();
        if (restaurant == null) {
            throw new BadRequestException("Table does not belong to a restaurant");
        }

        if (guests <= 0) {
            throw new BadRequestException("Guests must be > 0");
        }

        if (guests > table.getCapacity()) {
            throw new BadRequestException("Guests exceed table capacity");
        }

        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Cannot make reservation in the past");
        }

        LocalTime startTime = reservationTime.toLocalTime();
        if (startTime.isBefore(restaurant.getOpeningTime())
                || startTime.isAfter(restaurant.getClosingTime())) {
            throw new BadRequestException("Reservation time outside open hours");
        }

        LocalDateTime start = reservationTime;
        LocalDateTime end = reservationTime.plusHours(2);

        List<Reservation> conflicts =
                reservationRepository.findOverlappingReservations(tableId, start, end);

        if (!conflicts.isEmpty()) {
            throw new BadRequestException("Table already booked");
        }

        Reservation r = new Reservation();
        r.setCustomer(customer);
        r.setTable(table);
        r.setGuests(guests);
        r.setReservationTime(reservationTime);
        r.setStatus(ReservationStatus.PENDING);

        return reservationRepository.save(r);
    }

    public Reservation cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        ReservationStatus status = reservation.getStatus();
        if (status == ReservationStatus.CANCELLED) {
            throw new BadRequestException("Reservation already cancelled");
        }
        if (status == ReservationStatus.COMPLETED) {
            throw new BadRequestException("Completed reservations cannot be cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    public Reservation confirmReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new BadRequestException("Only pending reservations can be confirmed");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        return reservationRepository.save(reservation);
    }

    public Reservation completeReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed reservations can be completed");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        return reservationRepository.save(reservation);
    }

    public List<Reservation> getReservationsByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }
        return reservationRepository.findByCustomerId(customerId);
    }

    public List<Table> checkAvailability(Long restaurantId, LocalDateTime reservationTime, int guests) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant not found");
        }

        List<Table> allTables = tableRepository.findByRestaurantId(restaurantId);
        LocalDateTime start = reservationTime;
        LocalDateTime end = reservationTime.plusHours(2);

        List<Long> bookedTableIds = reservationRepository.findBookedTableIds(restaurantId, start, end);

        return allTables.stream()
                .filter(t -> !bookedTableIds.contains(t.getId()) && t.getCapacity() >= guests)
                .collect(Collectors.toList());
    }
}

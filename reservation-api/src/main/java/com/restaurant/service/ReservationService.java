package com.restaurant.service;

import com.restaurant.exception.BusinessException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.TableEntity;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableEntityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@Transactional
public class ReservationService {

    private static final int RESERVATION_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final TableEntityRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantService restaurantService;

    public ReservationService(ReservationRepository reservationRepository,
                              TableEntityRepository tableRepository,
                              CustomerRepository customerRepository,
                              RestaurantService restaurantService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.restaurantService = restaurantService;
    }

    public Reservation createReservation(Long restaurantId, Long tableId, Long customerId,
                                         Reservation reservation) {
        TableEntity table = findTable(tableId);
        Customer customer = findCustomer(customerId);
        var restaurant = restaurantService.getById(restaurantId);
        ensureTableBelongsToRestaurant(table, restaurantId);
        validateTableCapacity(reservation, table);
        validateReservationTime(reservation, restaurant.getOpeningTime(), restaurant.getClosingTime());
        checkAvailability(reservation, table);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        return reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation getById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    public void cancel(Long id) {
        Reservation reservation = getById(id);
        if (reservation.getStatus() == com.restaurant.model.ReservationStatus.CANCELLED) {
            throw new BusinessException("Reservation already cancelled");
        }
        reservation.setStatus(com.restaurant.model.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    private TableEntity findTable(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }

    private void ensureTableBelongsToRestaurant(TableEntity table, Long restaurantId) {
        if (table.getRestaurant() == null || !restaurantId.equals(table.getRestaurant().getId())) {
            throw new BusinessException("Table does not belong to restaurant");
        }
    }

    private void validateTableCapacity(Reservation reservation, TableEntity table) {
        if (reservation.getNumberOfGuests() > table.getCapacity()) {
            throw new BusinessException("Guest count exceeds table capacity");
        }
    }

    private void validateReservationTime(Reservation reservation, LocalTime opening, LocalTime closing) {
        LocalDateTime start = reservation.getReservationTime();
        LocalDateTime end = start.plusHours(RESERVATION_DURATION_HOURS);
        if (!start.isAfter(LocalDateTime.now())) {
            throw new BusinessException("Reservation time must be in the future");
        }
        if (start.toLocalTime().isBefore(opening) || end.toLocalTime().isAfter(closing)) {
            throw new BusinessException("Reservation time is outside opening hours");
        }
    }

    private void checkAvailability(Reservation reservation, TableEntity table) {
        LocalDateTime newStart = reservation.getReservationTime();
        LocalDateTime newEnd = newStart.plusHours(RESERVATION_DURATION_HOURS);
        boolean conflict = reservationRepository.findByTableId(table.getId()).stream()
                .filter(this::isActive)
                .anyMatch(existing -> overlaps(existing, newStart, newEnd));
        if (conflict) {
            throw new BusinessException("Table is already reserved at this time");
        }
    }

    private boolean isActive(Reservation reservation) {
        return reservation.getStatus() != ReservationStatus.CANCELLED;
    }

    private boolean overlaps(Reservation existing, LocalDateTime newStart, LocalDateTime newEnd) {
        LocalDateTime existingStart = existing.getReservationTime();
        LocalDateTime existingEnd = existingStart.plusHours(RESERVATION_DURATION_HOURS);
        return newStart.isBefore(existingEnd) && existingStart.isBefore(newEnd);
    }
}

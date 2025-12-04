package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.ReservationRequestDto;
import com.restaurant.reservation_api.dto.response.ReservationResponseDto;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.TableEntity;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableEntityRepository;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private TableEntityRepository tableEntityRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public ReservationResponseDto createReservation(ReservationRequestDto dto) {
        TableEntity table = tableEntityRepository.findById(dto.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + dto.getTableId()));
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + dto.getCustomerId()));

        validateReservationRules(dto, table);

        checkForConflicts(dto, table);

        Reservation reservation = buildReservation(dto, table, customer);
        reservation = reservationRepository.save(reservation);

        return mapToResponseDto(reservation);
    }

    private void validateReservationRules(ReservationRequestDto dto, TableEntity table) {
        if (dto.getReservationTime().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book reservations in the past");
        }
        if (dto.getGuests() > table.getCapacity()) {
            throw new ValidationException("Number of guests exceeds table capacity");
        }
        Restaurant restaurant = table.getRestaurant();
        if (!isWithinOpeningHours(dto.getReservationTime(), restaurant)) {
            throw new ValidationException("Reservation time is outside restaurant opening hours");
        }
    }

    private void checkForConflicts(ReservationRequestDto dto, TableEntity table) {
        LocalDateTime start = dto.getReservationTime().minusHours(1); // 假设1小时缓冲
        LocalDateTime end = dto.getReservationTime().plusHours(1);
        List<ReservationStatus> ignoredStatuses = Arrays.asList(ReservationStatus.CANCELLED,
                ReservationStatus.COMPLETED);
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(table.getId(), start, end,
                ignoredStatuses);
        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table is already booked for the requested time slot");
        }
    }

    private Reservation buildReservation(ReservationRequestDto dto, TableEntity table, Customer customer) {
        Reservation reservation = new Reservation();
        reservation.setReservationTime(dto.getReservationTime());
        reservation.setGuests(dto.getGuests());
        reservation.setTableEntity(table);
        reservation.setCustomer(customer);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        return reservation;
    }

    private ReservationResponseDto mapToResponseDto(Reservation reservation) {
        ReservationResponseDto response = new ReservationResponseDto();
        response.setId(reservation.getId());
        response.setReservationTime(reservation.getReservationTime());
        response.setGuests(reservation.getGuests());
        response.setStatus(reservation.getStatus().name());
        response.setTableId(reservation.getTableEntity().getId());
        response.setCustomerId(reservation.getCustomer().getId());
        return response;
    }

    private boolean isWithinOpeningHours(LocalDateTime reservationTime, Restaurant restaurant) {
        return reservationTime.toLocalTime().isAfter(restaurant.getOpeningTime()) &&
                reservationTime.toLocalTime().isBefore(restaurant.getClosingTime());
    }

    // TODO: 添加其他方法，如cancelReservation(Long id)、getReservationById(Long id)等
}
package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.entity.*;
import com.restaurant.exception.BadRequestException;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.DiningTableRepository;
import com.restaurant.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private static final int DINING_DURATION_MINUTES = 120;

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final DiningTableRepository tableRepository;

    public ReservationService(ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            DiningTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.tableRepository = tableRepository;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        DiningTable table = findTable(request.getTableId());
        Customer customer = findCustomer(request.getCustomerId());
        LocalDateTime time = request.getReservationTime();
        validateReservationTime(time, table.getRestaurant());
        validateTableCapacity(table, request.getPartySize());
        validateNoConflict(table, time);
        Reservation reservation = new Reservation(
                time, request.getPartySize(), ReservationStatus.PENDING, customer, table);
        return new ReservationResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
                reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel a reservation that is already " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }
        return reservationRepository.findByCustomerIdOrderByReservationTimeDesc(customerId)
                .stream()
                .map(ReservationResponse::new)
                .collect(Collectors.toList());
    }

    private void validateReservationTime(LocalDateTime time, Restaurant restaurant) {
        if (time.isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Cannot book a reservation in the past");
        }

        if (time.toLocalTime().isBefore(restaurant.getOpeningTime()) ||
                time.toLocalTime().plusMinutes(DINING_DURATION_MINUTES).isAfter(restaurant.getClosingTime())) {
            throw new BadRequestException("Reservation time is outside of operating hours");
        }
    }

    private void validateTableCapacity(DiningTable table, int partySize) {
        if (partySize > table.getCapacity()) {
            throw new BadRequestException("Party size exceeds table capacity");
        }
    }

    private void validateNoConflict(DiningTable table, LocalDateTime time) {

        LocalDateTime checkStart = time.minusMinutes(DINING_DURATION_MINUTES);
        LocalDateTime checkEnd = time.plusMinutes(DINING_DURATION_MINUTES);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                table.getId(), checkStart, checkEnd);

        if (!conflicts.isEmpty()) {
            throw new ConflictException("Table is already booked for this time slot");
        }
    }

    private DiningTable findTable(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
    }
}
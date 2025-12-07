package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateReservationRequest;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.model.*;
import com.restaurant.reservationapi.repository.ReservationRepository;
import com.restaurant.reservationapi.service.finder.ReservationFinder;
import com.restaurant.reservationapi.service.validator.ReservationValidator;
import com.restaurant.reservationapi.util.DtoConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private DtoConverter dtoConverter;

    @Autowired
    private ReservationValidator validator;

    @Autowired
    private ReservationFinder finder;

    public ReservationResponse createReservation(CreateReservationRequest request) {
        validator.validateReservationRequest(request);

        Customer customer = finder.findCustomerById(request.getCustomerId());
        DiningTable table = finder.findTableById(request.getTableId());
        validator.validateBusinessRules(request, table);

        Reservation reservation = createReservationFromRequest(request, customer, table);
        Reservation savedReservation = reservationRepository.save(reservation);

        return dtoConverter.toReservationResponse(savedReservation);
    }

    public ReservationResponse confirmReservation(Long reservationId) {
        Reservation reservation = finder.findReservationById(reservationId);
        validator.validateReservationForConfirmation(reservation);

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updatedReservation = reservationRepository.save(reservation);

        return dtoConverter.toReservationResponse(updatedReservation);
    }

    public ReservationResponse completeReservation(Long reservationId) {
        Reservation reservation = finder.findReservationById(reservationId);
        validator.validateReservationForCompletion(reservation);

        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation updatedReservation = reservationRepository.save(reservation);

        return dtoConverter.toReservationResponse(updatedReservation);
    }

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = finder.findReservationById(reservationId);
        validator.validateCancellation(reservation);

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);

        return dtoConverter.toReservationResponse(updatedReservation);
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = finder.findReservationById(id);
        return dtoConverter.toReservationResponse(reservation);
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAllOrderByReservationTimeDesc().stream()
                .map(dtoConverter::toReservationResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getTableReservations(Long tableId) {
        validator.validateTableExists(tableId);
        return reservationRepository.findByTableIdOrderByReservationTimeDesc(tableId).stream()
                .map(dtoConverter::toReservationResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        validator.validateCustomerExists(customerId);
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(dtoConverter::toReservationResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getReservationsByStatus(ReservationStatus status) {
        return reservationRepository.findByStatusOrderByReservationTimeAsc(status).stream()
                .map(dtoConverter::toReservationResponse)
                .collect(Collectors.toList());
    }

    public List<Reservation> findReservationsWithinTimeRange(Long tableId, LocalDateTime startTime,
                                                             LocalDateTime endTime, List<ReservationStatus> statuses) {
        return reservationRepository.findReservationsWithinTimeRange(tableId, startTime, endTime, statuses);
    }

    private Reservation createReservationFromRequest(CreateReservationRequest request,
                                                     Customer customer, DiningTable table) {
        Reservation reservation = new Reservation(
                request.getReservationTime(),
                request.getNumberOfGuests(),
                customer,
                table
        );
        reservation.setStatus(ReservationStatus.PENDING);
        return reservation;
    }
}
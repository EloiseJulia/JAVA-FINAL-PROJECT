package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.entity.*;
import com.restaurant.exception.custom.InvalidRequestException;
import com.restaurant.exception.custom.ResourceNotFoundException;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantService restaurantService;
    private final ReservationValidator reservationValidator;
    private final ReservationMapper reservationMapper;
    
    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        RestaurantTable table = restaurantService.findTableById(request.getTableId());
        Customer customer = findCustomerById(request.getCustomerId());
        
        reservationValidator.validateReservation(request, table, customer);
        
        List<Reservation> existingReservations = reservationRepository
            .findConflictingReservations(
                table.getId(),
                request.getReservationTime(),
                request.getReservationTime().plusMinutes(table.getRestaurant().getTimeSlotDuration()),
                List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)
            );
        
        reservationValidator.validateNoDoubleBooking(
            table, request.getReservationTime(), table.getRestaurant(), existingReservations);
        
        Reservation reservation = buildReservation(request, table, customer);
        Reservation savedReservation = reservationRepository.save(reservation);
        
        return reservationMapper.toResponse(savedReservation);
    }
    
    @Transactional
    public ReservationResponse cancelReservation(Long reservationId, Long customerId) {
        Reservation reservation = reservationRepository
            .findByIdAndCustomerId(reservationId, customerId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "failed to find the order or this order is not belong to customer"));
        
        validateCancellable(reservation);
        reservation.setStatus(ReservationStatus.CANCELLED);
        
        Reservation updatedReservation = reservationRepository.save(reservation);
        return reservationMapper.toResponse(updatedReservation);
    }
    
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("failed to find the order " + id ));
        return reservationMapper.toResponse(reservation);
    }
    
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        return reservationRepository.findByCustomerId(customerId)
            .stream()
            .map(reservationMapper::toResponse)
            .collect(java.util.stream.Collectors.toList());
    }
    
    private Customer findCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("failed to find the customer" + customerId ));
    }
    
    private void validateCancellable(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new InvalidRequestException("order has cancelled");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new InvalidRequestException("cannot cancel booked order");
        }
    }
    
    private Reservation buildReservation(CreateReservationRequest request, 
                                        RestaurantTable table, 
                                        Customer customer) {
        Reservation reservation = new Reservation();
        reservation.setTable(table);
        reservation.setCustomer(customer);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setPartySize(request.getPartySize());
        reservation.setStatus(ReservationStatus.PENDING);
        return reservation;
    }
}
package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateReservationRequest;
import com.restaurant.reservation_api.dto.ReservationResponse;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.exception.BusinessRuleViolationException;
import com.restaurant.reservation_api.exception.ReservationConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public ReservationResponse createReservation(CreateReservationRequest request) {
        LocalDateTime reservationTime = request.getReservationTime();

        // Ensure restaurant exists and business rules are satisfied BEFORE
        // creating/saving reservation
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        validateBusinessHours(restaurant, reservationTime);

        LocalDateTime startTime = reservationTime.minusHours(2);
        LocalDateTime endTime = reservationTime.plusHours(2);
        List<TableEntity> availableTables = tableRepository.findAvailableTables(
                request.getRestaurantId(), request.getPartySize(), startTime, endTime);

        if (availableTables.isEmpty()) {
            throw new ReservationConflictException("No available tables for the requested time and party size");
        }

        TableEntity selectedTable = availableTables.get(0);
        Reservation reservation = new Reservation();
        reservation.setCustomer(request.getCustomerName());
        reservation.setCustomerPhone(request.getCustomerPhone());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setPartySize(request.getPartySize());
        reservation.setTable(selectedTable);

        Reservation savedReservation = reservationRepository.save(reservation);

        return new ReservationResponse(savedReservation);
    }

    private void validateBusinessHours(Restaurant restaurant, LocalDateTime reservationTime) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'validateBusinessHours'");
    }

    /**
     * check if the reservation time is within business hours
     * 
     * @param reservationTime
     * @param restaurant
     * @return true if within business hours, false otherwise
     */
    public boolean isWithinBusinessHours(LocalDateTime reservationTime, Restaurant restaurant) {
        if (restaurant == null) {
            throw new BusinessException("The restaurant does not exist");
        }

        LocalTime reservationLocalTime = reservationTime.toLocalTime();
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();

        if (openingTime == null || closingTime == null) {
            throw new BusinessException("The restaurant's business hours are not set properly");
        }

        return !reservationLocalTime.isBefore(openingTime) &&
                !reservationLocalTime.isAfter(closingTime);
    }

    /**
     * check if the reservation time is a business day
     * 
     * @param reservationTime
     * @param restaurant
     * @return
     */
    public boolean isBusinessDay(LocalDateTime reservationTime, Restaurant restaurant) {

        return true;
    }

    /**
     * chceck and validate the reservation time against business rules
     * 
     * @param reservationTime
     * @param restaurant
     * @throws BusinessException
     */
    public void validateReservationTime(LocalDateTime reservationTime, Restaurant restaurant) {
        if (!isBusinessDay(reservationTime, restaurant)) {
            throw new BusinessException("the reservation date is not a business day");
        }

        if (!isWithinBusinessHours(reservationTime, restaurant)) {
            LocalTime openingTime = restaurant.getOpeningTime();
            LocalTime closingTime = restaurant.getClosingTime();
            throw new BusinessException(String.format(
                    "The time is not in service,Service time:%s - %s",
                    openingTime.toString(),
                    closingTime.toString()));
        }

        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Cannot make reservation in the past");
        }

        LocalDateTime maxFutureDate = LocalDateTime.now().plusDays(30);
        if (reservationTime.isAfter(maxFutureDate)) {
            throw new BusinessException("Most advance reservation is 30 days");
        }
    }

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() == Reservation.ReservationStatus.CANCELLED) {
            throw new BusinessRuleViolationException("The reservation is already cancelled");
        }

        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);
        return new ReservationResponse(updatedReservation);
    }

    public List<ReservationResponse> getReservationsByPhone(String phone) {
        List<Reservation> reservations = reservationRepository.findByCustomerPhoneOrderByReservationTimeDesc(phone);
        return reservations.stream()
                .map(ReservationResponse::new)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getReservationsByDate(LocalDateTime date) {
        LocalDateTime startOfDay = date.with(LocalTime.MIN);
        LocalDateTime endOfDay = date.with(LocalTime.MAX);

        List<Reservation> reservations = reservationRepository.findByReservationTimeBetween(startOfDay, endOfDay);
        return reservations.stream()
                .map(ReservationResponse::new)
                .collect(Collectors.toList());
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return new ReservationResponse(reservation);
    }

}
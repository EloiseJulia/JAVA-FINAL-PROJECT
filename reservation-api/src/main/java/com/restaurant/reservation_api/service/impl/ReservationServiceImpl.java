package com.restaurant.reservation_api.service.impl;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationSummaryResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import com.restaurant.reservation_api.service.ReservationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl implements ReservationService {
    private static final String RESERVATION_PREFIX = "RSV";
    private static final int RANDOM_CODE_LENGTH = 4;
    
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;
    private final TimeSlotRepository timeSlotRepository;

    public ReservationServiceImpl(
        ReservationRepository reservationRepository,
        CustomerRepository customerRepository,
        RestaurantRepository restaurantRepository,
        DiningTableRepository diningTableRepository,
        TimeSlotRepository timeSlotRepository
    ) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    @Override
    public Reservation createReservation(CreateReservationRequest request) {
        validateReservationRequest(request);
        return createAndSaveReservation(request);
    }

    @Override
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    @Override
    public Reservation cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);
        
        if (!isReservationValidForCancellation(reservation)) {
            throw new ConflictException("Reservation cannot be cancelled");
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    @Override
    public List<ReservationSummaryResponse> getCustomerReservations(Long customerId) {
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        return reservations.stream()
                .map(this::convertToSummary)
                .collect(Collectors.toList());
    }

    @Override
    public Reservation getReservationByCode(String reservationCode) {
        return reservationRepository.findByReservationCode(reservationCode)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    @Override
    public boolean isReservationValidForCancellation(Reservation reservation) {
        return reservation.getStatus() == ReservationStatus.PENDING
                || reservation.getStatus() == ReservationStatus.CONFIRMED;
    }

    private void validateReservationRequest(CreateReservationRequest request) {
        if (request.getDate().isBefore(LocalDate.now())) {
            throw new ValidationException("Cannot book for past dates");
        }
        
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        
        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Time slot not found"));
        
        List<DiningTable> availableTables = diningTableRepository.findByRestaurantId(restaurant.getId()).stream()
                .filter(table -> table.getCapacity() >= request.getNumberOfGuests())
                .filter(table -> !reservationRepository.existsByTableAndDateAndTimeSlotId(
                    table, request.getDate(), timeSlot.getId()
                ))
                .collect(Collectors.toList());
        
        if (availableTables.isEmpty()) {
            throw new ConflictException("No available tables for the requested time and party size");
        }
    }

    private Reservation createAndSaveReservation(CreateReservationRequest request) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customerRepository.findById(request.getCustomerId()).get());
        reservation.setRestaurant(restaurantRepository.findById(request.getRestaurantId()).get());
        reservation.setDate(request.getDate());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCreatedAt(LocalDateTime.now());
        
        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId()).get();
        reservation.setTimeSlot(timeSlot);
        
        List<DiningTable> availableTables = diningTableRepository.findByRestaurantId(reservation.getRestaurant().getId()).stream()
                .filter(table -> table.getCapacity() >= request.getNumberOfGuests())
                .filter(table -> !reservationRepository.existsByTableAndDateAndTimeSlotId(
                    table, request.getDate(), timeSlot.getId()
                ))
                .collect(Collectors.toList());
        
        reservation.setTable(availableTables.get(0));
        reservation.setReservationCode(generateReservationCode());
        
        return reservationRepository.save(reservation);
    }

    private String generateReservationCode() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = generateRandomString(RANDOM_CODE_LENGTH);
        return RESERVATION_PREFIX + "-" + datePart + "-" + randomPart;
    }

    private String generateRandomString(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        
        for (int i = 0; i < length; i++) {
            sb.append(characters.charAt(random.nextInt(characters.length())));
        }
        
        return sb.toString();
    }

    private ReservationSummaryResponse convertToSummary(Reservation reservation) {
        ReservationSummaryResponse response = new ReservationSummaryResponse();
        response.setId(reservation.getId());
        response.setReservationCode(reservation.getReservationCode());
        response.setRestaurantName(reservation.getRestaurant().getName());
        response.setTableNumber(reservation.getTable().getTableNumber());
        response.setDate(reservation.getDate());
        
        String timeSlot = reservation.getTimeSlot().getStartTime() + " - " + 
                         reservation.getTimeSlot().getDurationMinutes() + " mins";
        response.setTimeSlot(timeSlot);
        
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus());
        return response;
    }
}
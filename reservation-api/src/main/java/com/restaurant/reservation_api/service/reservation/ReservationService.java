package com.restaurant.reservation_api.service.reservation;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.request.UpdateReservationRequest;
import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.service.customer.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final CustomerService customerService;
    private final ReservationValidator reservationValidator;
    private final AvailabilityChecker availabilityChecker;
    private final ReservationConverter reservationConverter;
    private final ReservationStatusManager statusManager;
    
    public ReservationService(ReservationRepository reservationRepository,
                              CustomerService customerService,
                              ReservationValidator reservationValidator,
                              AvailabilityChecker availabilityChecker,
                              ReservationConverter reservationConverter,
                              ReservationStatusManager statusManager) {
        this.reservationRepository = reservationRepository;
        this.customerService = customerService;
        this.reservationValidator = reservationValidator;
        this.availabilityChecker = availabilityChecker;
        this.reservationConverter = reservationConverter;
        this.statusManager = statusManager;
    }
    
    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        reservationValidator.validateReservationRequest(request);
        
        RestaurantTable table = reservationValidator.validateAndGetTable(request);
        Customer customer = customerService.findCustomerById(request.getCustomerId());
        
        Reservation reservation = createNewReservation(request, table, customer);
        Reservation savedReservation = reservationRepository.save(reservation);
        
        return reservationConverter.convertToResponse(savedReservation);
    }
    
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationValidator.findReservationById(id);
        return reservationConverter.convertToResponse(reservation);
    }
    
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        customerService.findCustomerById(customerId);
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        return reservationConverter.convertListToResponse(reservations);
    }
    
    @Transactional
    public ReservationResponse updateReservationStatus(Long id, UpdateReservationRequest request) {
        Reservation reservation = reservationValidator.findReservationById(id);
        statusManager.updateReservationStatus(reservation, request.getStatus());
        return reservationConverter.convertToResponse(reservation);
    }
    
    @Transactional(readOnly = true)
    public AvailabilityResponse checkAvailability(Long restaurantId, 
                                                  LocalDate date, 
                                                  LocalTime time,
                                                  Integer numberOfGuests) {
        return availabilityChecker.checkAvailability(restaurantId, date, time, numberOfGuests);
    }
    
    private Reservation createNewReservation(CreateReservationRequest request,
                                            RestaurantTable table,
                                            Customer customer) {
        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.getReservationDate());
        reservation.setReservationTime(request.getReservationTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setStatus(com.restaurant.reservation_api.model.ReservationStatus.PENDING);
        reservation.setTable(table);
        reservation.setCustomer(customer);
        return reservation;
    }
}
package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.CreateReservationRequest;
import com.restaurant.reservation_api.dto.CustomerDTO;
import com.restaurant.reservation_api.dto.ReservationDTO;
import com.restaurant.reservation_api.dto.RestaurantDTO;
import com.restaurant.reservation_api.dto.TableDTO;
import com.restaurant.reservation_api.entity.Customer;
import com.restaurant.reservation_api.entity.Reservation;
import com.restaurant.reservation_api.entity.ReservationStatus;
import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.RestaurantTable;
import com.restaurant.reservation_api.exception.BusinessRuleException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {
    
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    
    public ReservationService(ReservationRepository reservationRepository,
                             CustomerRepository customerRepository,
                             RestaurantRepository restaurantRepository,
                             RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
    }
    
    public ReservationDTO createReservation(CreateReservationRequest request) {
        validateReservationRequest(request);
        
        Customer customer = customerRepository.findById(request.customerId())
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.customerId()));
        
        Restaurant restaurant = restaurantRepository.findById(request.restaurantId())
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + request.restaurantId()));
        
        RestaurantTable table = findAvailableTable(restaurant.getId(), request.reservationDateTime(), request.numberOfGuests());
        
        Reservation reservation = new Reservation(
            customer,
            table,
            request.reservationDateTime(),
            request.numberOfGuests()
        );
        
        if (request.specialRequests() != null && !request.specialRequests().isBlank()) {
            reservation.setSpecialRequests(request.specialRequests());
        }
        
        Reservation saved = reservationRepository.save(reservation);
        return convertToDTO(saved);
    }
    
    public ReservationDTO getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        return convertToDTO(reservation);
    }
    
    public ReservationDTO cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        
        if (reservation.getStatus() != ReservationStatus.PENDING && 
            reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessRuleException("Only PENDING or CONFIRMED reservations can be cancelled");
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return convertToDTO(saved);
    }
    
    public List<ReservationDTO> getCustomerReservations(Long customerId) {
        return reservationRepository.findByCustomerId(customerId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    private void validateReservationRequest(CreateReservationRequest request) {
        if (request.reservationDateTime().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Cannot make reservations in the past");
        }
    }
    
    private RestaurantTable findAvailableTable(Long restaurantId, LocalDateTime reservationDateTime, Integer numberOfGuests) {
        List<RestaurantTable> availableTables = tableRepository.findAvailableTables(
            restaurantId,
            numberOfGuests,
            reservationDateTime
        );
        
        if (availableTables.isEmpty()) {
            throw new BusinessRuleException("No available tables for the requested date and time");
        }
        
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        
        validateOpeningHours(restaurant, reservationDateTime);
        
        return availableTables.get(0);
    }
    
    private void validateOpeningHours(Restaurant restaurant, LocalDateTime reservationDateTime) {
        LocalTime reservationTime = reservationDateTime.toLocalTime();
        LocalTime openingTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        
        if (reservationTime.isBefore(openingTime) || reservationTime.isAfter(closingTime)) {
            throw new BusinessRuleException(
                "Reservation time must be within restaurant opening hours: " + 
                openingTime + " - " + closingTime
            );
        }
    }
    
    private ReservationDTO convertToDTO(Reservation reservation) {
        CustomerDTO customerDTO = convertCustomerToDTO(reservation.getCustomer());
        RestaurantDTO restaurantDTO = convertRestaurantToDTO(reservation.getTable().getRestaurant());
        TableDTO tableDTO = convertTableToDTO(reservation.getTable());
        
        return new ReservationDTO(
            reservation.getId(),
            customerDTO,
            restaurantDTO,
            tableDTO,
            reservation.getReservationDateTime(),
            reservation.getNumberOfGuests(),
            reservation.getStatus(),
            reservation.getSpecialRequests()
        );
    }
    
    private CustomerDTO convertCustomerToDTO(Customer customer) {
        return new CustomerDTO(
            customer.getId(),
            customer.getFirstName(),
            customer.getLastName(),
            customer.getEmail(),
            customer.getPhone()
        );
    }
    
    private RestaurantDTO convertRestaurantToDTO(Restaurant restaurant) {
        return new RestaurantDTO(
            restaurant.getId(),
            restaurant.getName(),
            restaurant.getAddress(),
            restaurant.getPhone(),
            restaurant.getOpeningTime(),
            restaurant.getClosingTime(),
            null
        );
    }
    
    private TableDTO convertTableToDTO(RestaurantTable table) {
        return new TableDTO(
            table.getId(),
            table.getTableNumber(),
            table.getCapacity()
        );
    }
}


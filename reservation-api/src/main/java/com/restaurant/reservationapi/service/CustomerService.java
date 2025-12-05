package com.restaurant.reservationapi.service;

import com.restaurant.reservationapi.dto.request.CreateCustomerRequest;
import com.restaurant.reservationapi.dto.response.CustomerResponse;
import com.restaurant.reservationapi.dto.response.ReservationResponse;
import com.restaurant.reservationapi.exception.ConflictException;
import com.restaurant.reservationapi.exception.ResourceNotFoundException;
import com.restaurant.reservationapi.model.Customer;
import com.restaurant.reservationapi.model.Reservation;
import com.restaurant.reservationapi.repository.CustomerRepository;
import com.restaurant.reservationapi.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for managing customer-related operations in the restaurant
 * reservation system.
 * Handles customer registration, retrieval, and reservation history queries.
 * 
 * @author Your Name (optional)
 * @version 1.0
 * @since 2025-12-05
 */
@Service
public class CustomerService {

    // Repository dependencies for data access
    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;
    // Mapper for converting between DTOs and entity objects
    private final DtoMapper mapper;

    /**
     * Constructor for CustomerService with dependency injection.
     * 
     * @param customerRepository    Repository for customer entity data access
     * @param reservationRepository Repository for reservation entity data access
     * @param mapper                Mapper utility for DTO-entity conversions
     */
    public CustomerService(CustomerRepository customerRepository,
            ReservationRepository reservationRepository,
            DtoMapper mapper) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
        this.mapper = mapper;
    }

    /**
     * Registers a new customer in the system after validating email uniqueness.
     * 
     * @param request DTO containing customer registration details (name, email,
     *                phone)
     * @return CustomerResponse DTO with created customer details and ID
     * @throws ConflictException If the provided email is already registered in the
     *                           system
     */
    public CustomerResponse registerNewCustomer(CreateCustomerRequest request) {
        // Check if email already exists in the database
        if (customerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ConflictException("Email address is already registered.");
        }

        // Convert DTO to entity and save to database
        Customer customer = mapper.toCustomer(request);
        Customer savedCustomer = customerRepository.save(customer);

        // Convert saved entity back to response DTO
        return mapper.toCustomerResponse(savedCustomer);
    }

    /**
     * Retrieves customer details by their unique ID.
     * 
     * @param customerId Unique identifier of the customer
     * @return CustomerResponse DTO with customer details (ID, name, email, phone)
     * @throws ResourceNotFoundException If no customer exists with the provided ID
     */
    public CustomerResponse findCustomerById(Long customerId) {
        // Delegate to entity finder and convert result to response DTO
        return mapper.toCustomerResponse(findCustomerEntityById(customerId));
    }

    /**
     * Retrieves the reservation history for a specific customer, ordered by
     * reservation start time (newest first).
     * Validates that the customer exists before fetching reservations.
     * 
     * @param customerId Unique identifier of the customer
     * @return List of ReservationResponse DTOs containing reservation details (ID,
     *         date, party size, status)
     * @throws ResourceNotFoundException If no customer exists with the provided ID
     */
    public List<ReservationResponse> getReservationHistory(Long customerId) {
        // First validate customer exists (throws exception if not found)
        findCustomerEntityById(customerId);

        // Fetch reservations ordered by start time descending (newest first)
        List<Reservation> reservations = reservationRepository.findByCustomerIdOrderByStartTimeDesc(customerId);

        // Convert reservation entities to response DTOs
        return reservations.stream()
                .map(mapper::toReservationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Internal helper method to retrieve a Customer entity by ID with proper
     * exception handling.
     * Used across multiple service methods to ensure consistent customer existence
     * validation.
     * 
     * @param customerId Unique identifier of the customer
     * @return Persisted Customer entity from the database
     * @throws ResourceNotFoundException If no customer exists with the provided ID
     */
    public Customer findCustomerEntityById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
    }
}
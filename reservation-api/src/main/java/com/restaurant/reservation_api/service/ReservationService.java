package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.CustomerResponse;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.dto.response.TableResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.CustomerModel;
import com.restaurant.reservation_api.model.ReservationModel;
import com.restaurant.reservation_api.model.TableModel;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(ReservationRepository reservationRepository,
            TableRepository tableRepository,
            CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    // Create reservation
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // Validate reservation date (cannot be past date)
        if (request.getDate().isBefore(LocalDate.now())) {
            throw new ValidationException("Reservation date cannot be in the past");
        }

        // Validate table existence
        TableModel table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID " + request.getTableId()));

        // Validate customer existence
        CustomerModel customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Customer not found with ID " + request.getCustomerId()));

        // Validate guest count does not exceed table capacity
        if (request.getGuestCount() > table.getCapacity()) {
            throw new ValidationException("Guest count (" + request.getGuestCount() + ") exceeds table capacity ("
                    + table.getCapacity() + ")");
        }

        // Validate table availability (same date)
        List<ReservationModel> existingReservations = reservationRepository.findBytableIdAndReserveDate(table.getId(),
                request.getDate());
        if (!existingReservations.isEmpty()) {
            throw new ConflictException(
                    "Table " + table.getTableNumber() + " is already reserved on " + request.getDate());
        }

        // Convert DTO to entity
        ReservationModel reservation = new ReservationModel();
        reservation.setDate(request.getDate());
        reservation.setTime(request.getTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(ReservationModel.ReservationStatus.PENDING); // Default status: PENDING
        reservation.setTable(table);
        reservation.setCustomer(customer);

        // Save reservation
        ReservationModel savedReservation = reservationRepository.save(reservation);
        return toReservationResponse(savedReservation);
    }

    // Get reservation details by ID
    public ReservationResponse getReservationById(Long id) {
        ReservationModel reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation with ID " + id + " not found"));
        return toReservationResponse(reservation);
    }

    // Cancel reservation
    public ReservationResponse cancelReservation(Long id) {
        ReservationModel reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation with ID " + id + " not found"));

        // Validate reservation status (cannot cancel cancelled/completed reservations)
        if (reservation.getStatus() == ReservationModel.ReservationStatus.CANCELLED) {
            throw new ConflictException("This reservation has already been cancelled");
        }
        if (reservation.getStatus() == ReservationModel.ReservationStatus.COMPLETED) {
            throw new ConflictException("Completed reservations cannot be cancelled");
        }

        // Update status to CANCELLED
        reservation.setStatus(ReservationModel.ReservationStatus.CANCELLED);
        ReservationModel updatedReservation = reservationRepository.save(reservation);
        return toReservationResponse(updatedReservation);
    }

    // Get customer's reservation history
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        // Validate customer existence
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer with ID " + customerId + " not found");
        }
        // Get all reservations of the customer (sorted by date descending)
        List<ReservationModel> reservations = reservationRepository
                .findByCustomerIdOrderByReservationDateDesc(customerId);
        return reservations.stream()
                .map(this::toReservationResponse)
                .collect(Collectors.toList());
    }

    private ReservationResponse toReservationResponse(ReservationModel reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setDate(reservation.getDate());
        response.setTime(reservation.getTime());
        response.setGuestCount(reservation.getGuestCount());

        // Populate table information
        TableResponse tableResponse = new TableResponse();
        tableResponse.setId(reservation.getTable().getId());
        tableResponse.setTableNumber(reservation.getTable().getTableNumber());
        tableResponse.setCapacity(reservation.getTable().getCapacity());
        response.setTable(tableResponse);

        // Populate customer information
        CustomerResponse customerResponse = new CustomerResponse();
        customerResponse.setId(reservation.getCustomer().getId());
        customerResponse.setName(reservation.getCustomer().getName());
        response.setCustomer(customerResponse);

        return response;
    }

}

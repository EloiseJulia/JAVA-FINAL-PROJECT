package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.request.CreateReservationWithAutoAssignmentRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.dto.response.SmartTimeSlotSuggestion;
import com.restaurant.exception.ConflictException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.exception.ValidationException;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.Restaurant;
import com.restaurant.model.Table;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationService {
    
    private static final String RESERVATION_NOT_FOUND = "Reservation not found with ID: ";
    private static final String CANNOT_CANCEL_COMPLETED = "Cannot cancel a completed reservation";
    private static final String CANNOT_CANCEL_ALREADY_CANCELLED = "Reservation is already cancelled";
    private static final int TIME_SLOT_DURATION_HOURS = 2;
    
    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerService customerService;
    private final RestaurantService restaurantService;
    
    public ReservationService(
        ReservationRepository reservationRepository,
        TableRepository tableRepository,
        CustomerService customerService,
        RestaurantService restaurantService
    ) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerService = customerService;
        this.restaurantService = restaurantService;
    }
    
    public ReservationResponse createReservation(CreateReservationRequest request) {
        validateReservationTime(request.reservationTime());
        
        Table table = findTableById(request.tableId());
        Customer customer = customerService.findCustomerById(request.customerId());
        
        validateCapacity(table, request.numberOfGuests());
        validateOpeningHours(table, request.reservationTime());
        checkForDoubleBooking(table, request.reservationTime());
        
        Reservation reservation = new Reservation(
            request.reservationTime(),
            request.numberOfGuests(),
            table,
            customer
        );
        
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return mapToResponse(reservation);
    }
    
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = findReservationById(id);
        
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException(CANNOT_CANCEL_COMPLETED);
        }
        
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException(CANNOT_CANCEL_ALREADY_CANCELLED);
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        customerService.findCustomerById(customerId);
        return reservationRepository.findByCustomerId(customerId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(RESERVATION_NOT_FOUND + id));
    }
    
    private void validateReservationTime(LocalDateTime reservationTime) {
        if (reservationTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Reservation time must be in the future");
        }
    }
    
    private Table findTableById(Long tableId) {
        return tableRepository.findById(tableId)
            .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + tableId));
    }
    
    private void validateCapacity(Table table, Integer numberOfGuests) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ValidationException(
                "Number of guests (" + numberOfGuests + ") exceeds table capacity (" + table.getCapacity() + ")"
            );
        }
    }
    
    private void validateOpeningHours(Table table, LocalDateTime reservationTime) {
        var restaurant = restaurantService.findRestaurantById(table.getRestaurant().getId());
        LocalTime reservationTimeOnly = reservationTime.toLocalTime();
        
        if (reservationTimeOnly.isBefore(restaurant.getOpeningTime()) ||
            reservationTimeOnly.isAfter(restaurant.getClosingTime().minusHours(TIME_SLOT_DURATION_HOURS))) {
            throw new ValidationException(
                "Reservation time must be within restaurant opening hours: " +
                restaurant.getOpeningTime() + " - " + restaurant.getClosingTime()
            );
        }
    }
    
    private void checkForDoubleBooking(Table table, LocalDateTime reservationTime) {
        LocalDateTime slotStart = reservationTime;
        LocalDateTime slotEnd = reservationTime.plusHours(TIME_SLOT_DURATION_HOURS);
        
        List<ReservationStatus> activeStatuses = List.of(
            ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED
        );
        
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
            table.getId(),
            activeStatuses,
            slotStart,
            slotEnd
        );
        
        if (!conflicts.isEmpty()) {
            throw new ConflictException(
                "Table is already booked for this time slot"
            );
        }
    }
    
    public List<SmartTimeSlotSuggestion> getSmartTimeSlotSuggestions(Long restaurantId, LocalDate date, Integer numberOfGuests) {
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);
        List<Reservation> reservations = reservationRepository.findByRestaurantIdAndDate(
            restaurantId, date.atStartOfDay(), date.plusDays(1).atStartOfDay()
        );
        
        List<SmartTimeSlotSuggestion> suggestions = new ArrayList<>();
        LocalTime currentTime = restaurant.getOpeningTime();
        LocalTime closingTime = restaurant.getClosingTime();
        int maxIterations = 20;
        int iterationCount = 0;
        
        while (currentTime.plusHours(TIME_SLOT_DURATION_HOURS).isBefore(closingTime) ||
               currentTime.plusHours(TIME_SLOT_DURATION_HOURS).equals(closingTime)) {
            
            if (iterationCount++ >= maxIterations) {
                break;
            }
            
            LocalDateTime slotStart = date.atTime(currentTime);
            LocalDateTime slotEnd = slotStart.plusHours(TIME_SLOT_DURATION_HOURS);
            
            List<Table> availableTables = findAvailableTables(tables, reservations, slotStart, slotEnd, numberOfGuests);
            int availableCount = availableTables.size();
            
            String recommendation = generateRecommendation(availableCount, numberOfGuests, currentTime);
            
            suggestions.add(new SmartTimeSlotSuggestion(
                currentTime,
                availableCount,
                numberOfGuests,
                recommendation
            ));
            
            LocalTime nextTime = currentTime.plusHours(TIME_SLOT_DURATION_HOURS);
            if (nextTime.equals(currentTime) || nextTime.isBefore(currentTime)) {
                break;
            }
            currentTime = nextTime;
        }
        
        return suggestions.stream()
            .sorted(Comparator.comparing(SmartTimeSlotSuggestion::availableTables).reversed())
            .collect(Collectors.toList());
    }
    
    public ReservationResponse createReservationWithAutoAssignment(CreateReservationWithAutoAssignmentRequest request) {
        restaurantService.findRestaurantById(request.restaurantId());
        Customer customer = customerService.findCustomerById(request.customerId());
        
        LocalDateTime preferredDateTime = request.date().atTime(request.preferredTime());
        validateReservationTime(preferredDateTime);
        
        List<Table> tables = tableRepository.findByRestaurantId(request.restaurantId());
        List<Reservation> reservations = reservationRepository.findByRestaurantIdAndDate(
            request.restaurantId(), request.date().atStartOfDay(), request.date().plusDays(1).atStartOfDay()
        );
        
        Table assignedTable = findBestAvailableTable(
            tables, reservations, preferredDateTime, request.numberOfGuests(), request.flexibleTime()
        );
        
        if (assignedTable == null) {
            throw new ConflictException("No available table found for the requested time and party size");
        }
        
        validateCapacity(assignedTable, request.numberOfGuests());
        validateOpeningHours(assignedTable, preferredDateTime);
        checkForDoubleBooking(assignedTable, preferredDateTime);
        
        Reservation reservation = new Reservation(
            preferredDateTime,
            request.numberOfGuests(),
            assignedTable,
            customer
        );
        
        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }
    
    private List<Table> findAvailableTables(
        List<Table> tables,
        List<Reservation> reservations,
        LocalDateTime slotStart,
        LocalDateTime slotEnd,
        Integer numberOfGuests
    ) {
        List<ReservationStatus> activeStatuses = List.of(
            ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED
        );
        
        return tables.stream()
            .filter(table -> table.getCapacity() >= numberOfGuests)
            .filter(table -> !isTableBooked(table, reservations, slotStart, slotEnd, activeStatuses))
            .collect(Collectors.toList());
    }
    
    private Table findBestAvailableTable(
        List<Table> tables,
        List<Reservation> reservations,
        LocalDateTime preferredTime,
        Integer numberOfGuests,
        Boolean flexibleTime
    ) {
        List<ReservationStatus> activeStatuses = List.of(
            ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED
        );
        
        LocalDateTime slotStart = preferredTime;
        LocalDateTime slotEnd = preferredTime.plusHours(TIME_SLOT_DURATION_HOURS);
        
        List<Table> candidates = tables.stream()
            .filter(table -> table.getCapacity() >= numberOfGuests)
            .filter(table -> !isTableBooked(table, reservations, slotStart, slotEnd, activeStatuses))
            .sorted(Comparator.comparing((Table t) -> Math.abs(t.getCapacity() - numberOfGuests)))
            .collect(Collectors.toList());
        
        if (!candidates.isEmpty()) {
            return candidates.get(0);
        }
        
        if (flexibleTime != null && flexibleTime) {
            return findBestTableInFlexibleTime(tables, reservations, preferredTime, numberOfGuests);
        }
        
        return null;
    }
    
    private Table findBestTableInFlexibleTime(
        List<Table> tables,
        List<Reservation> reservations,
        LocalDateTime preferredTime,
        Integer numberOfGuests
    ) {
        LocalTime preferredTimeOnly = preferredTime.toLocalTime();
        List<LocalTime> timeSlots = List.of(
            preferredTimeOnly.minusHours(2),
            preferredTimeOnly.minusHours(1),
            preferredTimeOnly.plusHours(1),
            preferredTimeOnly.plusHours(2)
        );
        
        for (LocalTime slot : timeSlots) {
            LocalDateTime slotStart = preferredTime.toLocalDate().atTime(slot);
            LocalDateTime slotEnd = slotStart.plusHours(TIME_SLOT_DURATION_HOURS);
            
            List<ReservationStatus> activeStatuses = List.of(
                ReservationStatus.PENDING,
                ReservationStatus.CONFIRMED
            );
            
            List<Table> available = tables.stream()
                .filter(table -> table.getCapacity() >= numberOfGuests)
                .filter(table -> !isTableBooked(table, reservations, slotStart, slotEnd, activeStatuses))
                .sorted(Comparator.comparing((Table t) -> Math.abs(t.getCapacity() - numberOfGuests)))
                .collect(Collectors.toList());
            
            if (!available.isEmpty()) {
                return available.get(0);
            }
        }
        
        return null;
    }
    
    private boolean isTableBooked(
        Table table,
        List<Reservation> reservations,
        LocalDateTime slotStart,
        LocalDateTime slotEnd,
        List<ReservationStatus> activeStatuses
    ) {
        return reservations.stream()
            .anyMatch(r -> r.getTable().getId().equals(table.getId()) &&
                activeStatuses.contains(r.getStatus()) &&
                isTimeOverlapping(r.getReservationTime(), slotStart, slotEnd));
    }
    
    private boolean isTimeOverlapping(LocalDateTime reservationTime, LocalDateTime slotStart, LocalDateTime slotEnd) {
        LocalDateTime reservationEnd = reservationTime.plusHours(TIME_SLOT_DURATION_HOURS);
        return reservationTime.isBefore(slotEnd) && reservationEnd.isAfter(slotStart);
    }
    
    private String generateRecommendation(int availableTables, int numberOfGuests, LocalTime time) {
        if (availableTables == 0) {
            return "No tables available";
        } else if (availableTables >= 3) {
            return "Excellent availability - multiple options";
        } else if (availableTables == 2) {
            return "Good availability - limited options";
        } else {
            return "Limited availability - book soon";
        }
    }
    
    private ReservationResponse mapToResponse(Reservation reservation) {
        return new ReservationResponse(
            reservation.getId(),
            reservation.getReservationTime(),
            reservation.getNumberOfGuests(),
            reservation.getStatus(),
            reservation.getTable().getId(),
            reservation.getTable().getTableNumber(),
            reservation.getTable().getRestaurant().getId(),
            reservation.getTable().getRestaurant().getName(),
            reservation.getCustomer().getId(),
            reservation.getCustomer().getName()
        );
    }
}


package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ReservationConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantOpeningHours;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantOpeningHoursRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantOpeningHoursRepository openingHoursRepository;
    private final AvailabilityService availabilityService;

    public ReservationService(ReservationRepository reservationRepository,
            CustomerRepository customerRepository,
            RestaurantRepository restaurantRepository,
            RestaurantOpeningHoursRepository openingHoursRepository,
            AvailabilityService availabilityService) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.openingHoursRepository = openingHoursRepository;
        this.availabilityService = availabilityService;
    }

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest req) {
        if (!req.isValidDuration()) {
            throw new ValidationException("Reservation duration must be at least 30 minutes");
        }

        Customer customer = customerRepository.findById(req.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + req.getCustomerId()));

        Restaurant restaurant = restaurantRepository.findById(req.getRestaurantId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Restaurant not found with ID: " + req.getRestaurantId()));

        // Validate opening hours
        validateOpeningHours(restaurant.getId(), req.getStartTime(), req.getEndTime());

        // find available tables for the requested time window
        List<RestaurantTable> available = availabilityService.findAvailableTables(restaurant.getId(),
                req.getStartTime(), req.getEndTime());
        List<RestaurantTable> chosen = availabilityService.pickTablesForGuests(available, req.getNumberOfGuests());

        if (chosen.isEmpty()) {
            throw new ReservationConflictException(
                    "No available tables for " + req.getNumberOfGuests() + " guests during the requested time");
        }

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setRestaurant(restaurant);
        reservation.setStartTime(req.getStartTime());
        reservation.setEndTime(req.getEndTime());
        reservation.setNumberOfGuests(req.getNumberOfGuests());
        reservation.setSpecialRequests(req.getSpecialRequests());

        // attach tables
        for (RestaurantTable t : chosen) {
            reservation.addTable(t);
        }

        Reservation saved = reservationRepository.save(reservation);
        return toDto(saved);
    }

    public List<ReservationResponse> findByCustomer(Long customerId) {
        return reservationRepository.findByCustomerId(customerId).stream().map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> findByRestaurant(Long restaurantId) {
        return reservationRepository.findByRestaurantId(restaurantId).stream().map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + reservationId));
        if (!r.cancel()) {
            throw new ValidationException("Reservation cannot be cancelled in its current state");
        }
        Reservation saved = reservationRepository.save(r);
        return toDto(saved);
    }

    private ReservationResponse toDto(Reservation r) {
        ReservationResponse resp = new ReservationResponse();
        resp.setId(r.getId());
        resp.setReservationNumber(r.getReservationNumber());
        resp.setStartTime(r.getStartTime());
        resp.setEndTime(r.getEndTime());
        resp.setNumberOfGuests(r.getNumberOfGuests());
        resp.setStatus(r.getStatus().name());
        resp.setSpecialRequests(r.getSpecialRequests());

        Customer c = r.getCustomer();
        if (c != null) {
            ReservationResponse.CustomerInfo ci = new ReservationResponse.CustomerInfo(c.getId(), c.getName(),
                    c.getEmail());
            resp.setCustomer(ci);
        }

        Restaurant rest = r.getRestaurant();
        if (rest != null) {
            ReservationResponse.RestaurantInfo ri = new ReservationResponse.RestaurantInfo(rest.getId(), rest.getName(),
                    rest.getAddress());
            resp.setRestaurant(ri);
        }

        List<ReservationResponse.TableInfo> tables = r.getTables().stream()
                .map(t -> new ReservationResponse.TableInfo(t.getId(), t.getTableNumber(), t.getCapacity()))
                .collect(Collectors.toList());
        resp.setTables(tables);
        resp.setCreatedAt(r.getCreatedAt());
        return resp;
    }

    /**
     * Validates that the reservation time is within the restaurant's opening hours.
     * If no opening hours are defined for the restaurant, validation passes.
     */
    private void validateOpeningHours(Long restaurantId, java.time.LocalDateTime startTime,
            java.time.LocalDateTime endTime) {
        DayOfWeek dayOfWeek = startTime.getDayOfWeek();
        Optional<RestaurantOpeningHours> hoursOpt = openingHoursRepository.findByRestaurantIdAndDayOfWeek(restaurantId,
                dayOfWeek);

        if (hoursOpt.isPresent()) {
            RestaurantOpeningHours hours = hoursOpt.get();
            LocalTime startLocalTime = startTime.toLocalTime();
            LocalTime endLocalTime = endTime.toLocalTime();

            // Check if reservation crosses midnight (end time is on a different day)
            boolean crossesMidnight = endTime.toLocalDate().isAfter(startTime.toLocalDate());

            // If crosses midnight or times are outside opening hours, reject
            if (crossesMidnight || !hours.isWithinOpeningHours(startLocalTime, endLocalTime)) {
                throw new ValidationException(
                        "Reservation time is outside restaurant opening hours. " +
                                "Restaurant is open from " + hours.getOpenTime() + " to " + hours.getCloseTime() +
                                " on " + dayOfWeek);
            }
        }
        // If no opening hours defined, we allow the reservation (restaurant assumed
        // open)
    }
}

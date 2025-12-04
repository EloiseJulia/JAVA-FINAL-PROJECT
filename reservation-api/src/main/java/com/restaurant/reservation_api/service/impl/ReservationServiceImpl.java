package com.restaurant.reservation_api.service.impl;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.restaurant.reservation_api.domain.DiningTable;
import com.restaurant.reservation_api.domain.OpeningHours;
import com.restaurant.reservation_api.domain.Reservation;
import com.restaurant.reservation_api.domain.ReservationStatus;
import com.restaurant.reservation_api.exception.BusinessRuleViolationException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.dto.CreateReservationRequest;
import com.restaurant.reservation_api.model.dto.ReservationView;
import com.restaurant.reservation_api.model.mapper.ReservationMapper;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.service.ReservationService;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final DiningTableRepository diningTableRepository;
    private final RestaurantRepository restaurantRepository;

    private static final long DEFAULT_SLOT_MINUTES = 120L;

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                  CustomerRepository customerRepository,
                                  DiningTableRepository diningTableRepository,
                                  RestaurantRepository restaurantRepository) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.diningTableRepository = diningTableRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Override
    @Transactional
    public ReservationView create(CreateReservationRequest req) {
        var customer = customerRepository.findById(req.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        var table = diningTableRepository.findById(req.diningTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Dining table not found"));

        var restaurant = restaurantRepository.findById(req.restaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (req.partySize() > table.getCapacity()) {
            throw new BusinessRuleViolationException("Party size exceeds table capacity");
        }

        LocalDate date = req.date();
        LocalTime start = req.startTime();
        LocalTime end = start.plus(DEFAULT_SLOT_MINUTES, ChronoUnit.MINUTES);

        // past time check
        Instant now = Instant.now();
        if (date.isBefore(LocalDate.now()) || (date.equals(LocalDate.now()) && end.isBefore(LocalTime.now()))) {
            throw new BusinessRuleViolationException("Cannot book past time");
        }

        // opening hours check
        DayOfWeek dow = date.getDayOfWeek();
        List<OpeningHours> hours = restaurant.getOpeningHours();
        boolean inOpen = hours.stream().anyMatch(h -> h.getWeekDay() == dow &&
                !start.isBefore(h.getOpenTime()) && !end.isAfter(h.getCloseTime()));
        if (!inOpen) {
            throw new BusinessRuleViolationException("Requested time is outside restaurant opening hours");
        }

        // overlap check
        var overlaps = reservationRepository.findOverlappingReservations(table.getId(), date, start, end);
        if (!overlaps.isEmpty()) {
            throw new BusinessRuleViolationException("Table already booked for the selected time slot");
        }

        Reservation r = new Reservation();
        r.setCustomer(customer);
        r.setDiningTable(table);
        r.setRestaurant(restaurant);
        r.setDate(date);
        r.setStartTime(start);
        r.setEndTime(end);
        r.setPartySize(req.partySize());
        r.setStatus(ReservationStatus.PENDING);
        r.setCreatedAt(now);

        Reservation saved = reservationRepository.save(r);

        return ReservationMapper.toView(saved);
    }

    @Override
    public ReservationView get(Long id) {
        return reservationRepository.findById(id)
                .map(ReservationMapper::toView)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (r.getStatus() != ReservationStatus.PENDING && r.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BusinessRuleViolationException("Only PENDING or CONFIRMED reservations can be cancelled");
        }
        r.setStatus(ReservationStatus.CANCELLED);
        r.setUpdatedAt(Instant.now());
        reservationRepository.save(r);
    }
}

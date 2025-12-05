package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final TableRepository tableRepository;
    // 这里保留未使用的字段，但可以添加注解抑制警告
    @SuppressWarnings("unused")
    private final RestaurantRepository restaurantRepository;

    private static final int RESERVATION_DURATION_HOURS = 2;
    private static final int MAX_DAYS_IN_ADVANCE = 90;
    private static final int MIN_HOURS_BEFORE_RESERVATION = 2;

    public ReservationResponse createReservation(CreateReservationRequest request) {
        validateReservationRequest(request);

        Customer customer = findCustomerById(request.customerId());
        RestaurantTable table = findTableById(request.tableId());
        // 这里使用了restaurant变量，但根据测试可能需要保留
        Restaurant restaurant = table.getRestaurant();

        validateReservationRules(request, table, restaurant);

        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.reservationDate());
        reservation.setReservationTime(request.reservationTime());
        reservation.setNumberOfGuests(request.numberOfGuests());
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        // 修复：设置创建时间
        reservation.setCreatedAt(LocalDateTime.now());

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(savedReservation);
    }

    public ReservationResponse createReservationWithAutoAssignment(CreateReservationRequest request) {
        validateReservationRequest(request);

        Customer customer = findCustomerById(request.customerId());
        RestaurantTable table = findBestAvailableTable(
                request.reservationDate(),
                request.reservationTime(),
                request.numberOfGuests());

        if (table == null) {
            throw new BusinessException("No suitable tables available for the requested time");
        }

        Restaurant restaurant = table.getRestaurant();
        validateReservationRules(request, table, restaurant);

        Reservation reservation = new Reservation();
        reservation.setReservationDate(request.reservationDate());
        reservation.setReservationTime(request.reservationTime());
        reservation.setNumberOfGuests(request.numberOfGuests());
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        // 修复：设置创建时间
        reservation.setCreatedAt(LocalDateTime.now());

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToReservationResponse(savedReservation);
    }

    private RestaurantTable findBestAvailableTable(LocalDate date, LocalTime time, Integer guests) {
        List<RestaurantTable> allTables = tableRepository.findAll();

        return allTables.stream()
                .filter(table -> table.getCapacity() >= guests)
                .filter(table -> isTableAvailable(table, date, time))
                .min((t1, t2) -> {
                    int diff1 = Math.abs(t1.getCapacity() - guests);
                    int diff2 = Math.abs(t2.getCapacity() - guests);

                    if (diff1 != diff2)
                        return Integer.compare(diff1, diff2);

                    return Integer.compare(t1.getCapacity(), t2.getCapacity());
                })
                .orElse(null);
    }

    private void validateReservationRequest(CreateReservationRequest request) {
        LocalDateTime reservationDateTime = LocalDateTime.of(
                request.reservationDate(), request.reservationTime());

        if (reservationDateTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Cannot make reservation in the past");
        }

        if (reservationDateTime.isAfter(LocalDateTime.now().plusDays(MAX_DAYS_IN_ADVANCE))) {
            throw new BusinessException(
                    String.format("Cannot make reservation more than %d days in advance", MAX_DAYS_IN_ADVANCE));
        }
    }

    private void validateReservationRules(CreateReservationRequest request, RestaurantTable table,
            Restaurant restaurant) {
        validateTableCapacity(request.numberOfGuests(), table);
        validateTableAvailability(request, table);
        validateRestaurantHours(request, restaurant);
        validateMinimumNoticePeriod(request);
    }

    private void validateTableCapacity(Integer numberOfGuests, RestaurantTable table) {
        if (numberOfGuests > table.getCapacity()) {
            throw new ConflictException(
                    String.format("Table capacity exceeded. Max: %d, Requested: %d",
                            table.getCapacity(), numberOfGuests));
        }

        if (numberOfGuests < 1) {
            throw new BusinessException("Number of guests must be at least 1");
        }
    }

    private void validateTableAvailability(CreateReservationRequest request, RestaurantTable table) {
        List<Reservation> activeReservations = reservationRepository
                .findActiveReservationsForTable(table.getId(), request.reservationDate());

        boolean hasConflict = activeReservations.stream()
                .anyMatch(reservation -> isTimeSlotOverlap(
                        reservation.getReservationTime(), request.reservationTime()));

        if (hasConflict) {
            throw new ConflictException("Table is already booked for this time slot");
        }
    }

    private boolean isTableAvailable(RestaurantTable table, LocalDate date, LocalTime time) {
        List<Reservation> activeReservations = reservationRepository
                .findActiveReservationsForTable(table.getId(), date);

        return activeReservations.stream()
                .noneMatch(reservation -> isTimeSlotOverlap(
                        reservation.getReservationTime(), time));
    }

    private boolean isTimeSlotOverlap(LocalTime reservedTime, LocalTime requestedTime) {
        LocalTime reservedEndTime = reservedTime.plusHours(RESERVATION_DURATION_HOURS);
        LocalTime requestedEndTime = requestedTime.plusHours(RESERVATION_DURATION_HOURS);

        return (requestedTime.isBefore(reservedEndTime) &&
                requestedEndTime.isAfter(reservedTime));
    }

    private void validateRestaurantHours(CreateReservationRequest request, Restaurant restaurant) {
        LocalTime reservationTime = request.reservationTime();
        LocalTime lastReservationTime = restaurant.getClosingTime()
                .minusHours(RESERVATION_DURATION_HOURS);

        if (reservationTime.isBefore(restaurant.getOpeningTime()) ||
                reservationTime.isAfter(lastReservationTime)) {
            throw new BusinessException(
                    String.format("Reservation time must be between %s and %s",
                            restaurant.getOpeningTime(),
                            lastReservationTime));
        }
    }

    private void validateMinimumNoticePeriod(CreateReservationRequest request) {
        LocalDateTime reservationDateTime = LocalDateTime.of(
                request.reservationDate(), request.reservationTime());
        LocalDateTime minimumDateTime = LocalDateTime.now().plusHours(MIN_HOURS_BEFORE_RESERVATION);

        if (reservationDateTime.isBefore(minimumDateTime)) {
            throw new BusinessException(
                    String.format("Reservation must be made at least %d hours in advance",
                            MIN_HOURS_BEFORE_RESERVATION));
        }
    }

    public ReservationResponse confirmReservation(Long reservationId) {
        Reservation reservation = findReservationById(reservationId);

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new BusinessException("Only PENDING reservations can be confirmed");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        // 修复：设置更新时间
        reservation.setUpdatedAt(LocalDateTime.now());
        Reservation savedReservation = reservationRepository.save(reservation);

        return mapToReservationResponse(savedReservation);
    }

    public ReservationResponse cancelReservation(Long reservationId) {
        Reservation reservation = findReservationById(reservationId);

        // 修改1：检查是否已经取消 - 返回 409
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }

        // 修改2：检查状态是否允许取消 - 也返回 409
        if (reservation.getStatus() != ReservationStatus.PENDING &&
                reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Only PENDING or CONFIRMED reservations can be cancelled. Current status: " +
                    reservation.getStatus());
        }

        LocalDateTime reservationDateTime = LocalDateTime.of(
                reservation.getReservationDate(), reservation.getReservationTime());

        if (reservationDateTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Cannot cancel past reservations");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        // 修复：设置更新时间
        reservation.setUpdatedAt(LocalDateTime.now());
        Reservation savedReservation = reservationRepository.save(reservation);

        return mapToReservationResponse(savedReservation);
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = findReservationById(id);
        return mapToReservationResponse(reservation);
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        List<Reservation> reservations = reservationRepository
                .findByCustomerIdOrderByReservationDateDesc(customerId);

        return reservations.stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    public List<ReservationResponse> getRestaurantReservations(Long restaurantId, LocalDate date) {
        List<Reservation> allReservations = reservationRepository
                .findActiveReservationsForRestaurant(restaurantId, date);

        return allReservations.stream()
                .map(this::mapToReservationResponse)
                .collect(Collectors.toList());
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void updateReservationStatuses() {
        LocalDate today = LocalDate.now();

        List<Reservation> pendingReservations = reservationRepository
                .findReservationsWithStatusBeforeToday("PENDING");

        for (Reservation reservation : pendingReservations) {
            if (reservation.getReservationDate().isBefore(today)) {
                reservation.setStatus(ReservationStatus.CANCELLED);
                reservation.setUpdatedAt(LocalDateTime.now());
                reservationRepository.save(reservation);
            }
        }

        List<Reservation> confirmedReservations = reservationRepository
                .findReservationsWithStatusBeforeToday("CONFIRMED");

        for (Reservation reservation : confirmedReservations) {
            if (reservation.getReservationDate().isBefore(today)) {
                reservation.setStatus(ReservationStatus.COMPLETED);
                reservation.setUpdatedAt(LocalDateTime.now());
                reservationRepository.save(reservation);
            }
        }
    }

    private Reservation findReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private Customer findCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private RestaurantTable findTableById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
    }

    private ReservationResponse mapToReservationResponse(Reservation reservation) {
        // 修复：处理可能的null值
        String createdAtStr = (reservation.getCreatedAt() != null)
                ? reservation.getCreatedAt().toString()
                : LocalDateTime.now().toString();

        String updatedAtStr = (reservation.getUpdatedAt() != null)
                ? reservation.getUpdatedAt().toString()
                : null;

        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationDate().toString(),
                reservation.getReservationTime().toString(),
                reservation.getNumberOfGuests(),
                reservation.getStatus().name(),
                new com.restaurant.reservation_api.dto.response.CustomerResponse(
                        reservation.getCustomer().getId(),
                        reservation.getCustomer().getFullName(),
                        reservation.getCustomer().getEmail(),
                        reservation.getCustomer().getPhone()),
                new com.restaurant.reservation_api.dto.response.TableResponse(
                        reservation.getTable().getId(),
                        reservation.getTable().getTableNumber(),
                        reservation.getTable().getCapacity(),
                        reservation.getTable().getRestaurant().getId()),
                createdAtStr,
                updatedAtStr);
    }
}
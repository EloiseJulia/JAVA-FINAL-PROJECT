package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateDiningTableRequest;
import com.restaurant.reservation_api.dto.request.CreateRestaurantRequest;
import com.restaurant.reservation_api.dto.request.UpdateRestaurantRequest;
import com.restaurant.reservation_api.dto.response.DiningTableResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.RestaurantSummaryResponse;
import com.restaurant.reservation_api.dto.response.TableAvailabilityResponse;
import com.restaurant.reservation_api.dto.response.TimeSlotResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.mapper.RestaurantMapper;
import com.restaurant.reservation_api.model.DiningTable;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.repository.DiningTableRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class RestaurantService {

    private static final Set<ReservationStatus> ACTIVE_STATUSES = EnumSet.of(ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED);

    private final RestaurantRepository restaurantRepository;
    private final DiningTableRepository diningTableRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationTimePolicy reservationTimePolicy;

    public RestaurantService(RestaurantRepository restaurantRepository,
            DiningTableRepository diningTableRepository,
            ReservationRepository reservationRepository,
            ReservationTimePolicy reservationTimePolicy) {
        this.restaurantRepository = restaurantRepository;
        this.diningTableRepository = diningTableRepository;
        this.reservationRepository = reservationRepository;
        this.reservationTimePolicy = reservationTimePolicy;
    }

    @Transactional(readOnly = true)
    public List<RestaurantSummaryResponse> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(RestaurantMapper::toRestaurantSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurant(Long restaurantId) {
        Restaurant restaurant = findRestaurant(restaurantId);
        return RestaurantMapper.toRestaurantResponse(restaurant);
    }

    public RestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        validateRestaurantName(request.getName(), null);
        Restaurant restaurant = buildRestaurantSkeleton(request);
        reservationTimePolicy.validateOpeningHours(restaurant);
        restaurant.setTables(mapTables(request.getTables()));
        Restaurant saved = restaurantRepository.save(restaurant);
        return RestaurantMapper.toRestaurantResponse(saved);
    }

    public RestaurantResponse updateRestaurant(Long restaurantId, UpdateRestaurantRequest request) {
        Restaurant restaurant = findRestaurant(restaurantId);
        validateRestaurantName(request.getName(), restaurant);
        applyUpdates(restaurant, request);
        reservationTimePolicy.validateOpeningHours(restaurant);
        return RestaurantMapper.toRestaurantResponse(restaurant);
    }

    public DiningTableResponse addTable(Long restaurantId, CreateDiningTableRequest request) {
        Restaurant restaurant = findRestaurant(restaurantId);
        ensureUniqueTableName(restaurant, request.getName());
        DiningTable table = new DiningTable();
        table.setName(request.getName());
        table.setCapacity(request.getCapacity());
        restaurant.addTable(table);
        restaurantRepository.save(restaurant);
        return RestaurantMapper.toDiningTableResponse(table);
    }

    public void removeTable(Long restaurantId, Long tableId) {
        DiningTable table = diningTableRepository.findByIdAndRestaurantId(tableId, restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found for restaurant"));
        boolean hasFutureBookings = reservationRepository.existsFutureReservations(
                table.getId(),
                LocalDateTime.now(),
                ACTIVE_STATUSES);
        if (hasFutureBookings) {
            throw new ConflictException("Cannot remove table with upcoming reservations");
        }
        Restaurant restaurant = table.getRestaurant();
        restaurant.removeTable(table);
        restaurantRepository.save(restaurant);
    }

    @Transactional(readOnly = true)
    public List<TableAvailabilityResponse> getAvailability(Long restaurantId, LocalDate date, Integer partySize) {
        Restaurant restaurant = findRestaurant(restaurantId);
        reservationTimePolicy.validateOpeningHours(restaurant);
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        return restaurant.getTables()
                .stream()
                .filter(table -> partySize == null || table.getCapacity() >= partySize)
                .map(table -> buildAvailabilityForTable(table, restaurant, dayStart, dayEnd))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TableAvailabilityResponse getTableAvailability(Long restaurantId, Long tableId, LocalDate date) {
        DiningTable table = diningTableRepository.findByIdAndRestaurantId(tableId, restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found for restaurant"));
        reservationTimePolicy.validateOpeningHours(table.getRestaurant());
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        return buildAvailabilityForTable(table, table.getRestaurant(), dayStart, dayEnd);
    }

    private Restaurant findRestaurant(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
    }

    private void validateRestaurantName(String name, Restaurant current) {
        if (name == null || name.isBlank()) {
            return;
        }
        Restaurant existing = current;
        if (existing != null && name.equalsIgnoreCase(existing.getName())) {
            return;
        }
        if (restaurantRepository.existsByNameIgnoreCase(name)) {
            throw new ValidationException("Restaurant name already exists");
        }
    }

    private Restaurant buildRestaurantSkeleton(CreateRestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        return restaurant;
    }

    private List<DiningTable> mapTables(List<CreateDiningTableRequest> tableRequests) {
        List<DiningTable> tables = new ArrayList<>();
        Set<String> names = tableRequests.stream()
                .map(req -> req.getName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        if (names.size() != tableRequests.size()) {
            throw new ValidationException("Table names must be unique within a restaurant");
        }
        for (CreateDiningTableRequest request : tableRequests) {
            DiningTable table = new DiningTable();
            table.setName(request.getName());
            table.setCapacity(request.getCapacity());
            tables.add(table);
        }
        return tables;
    }

    private void ensureUniqueTableName(Restaurant restaurant, String name) {
        boolean exists = restaurant.getTables()
                .stream()
                .anyMatch(table -> table.getName().equalsIgnoreCase(name));
        if (exists) {
            throw new ValidationException("Table name already exists for this restaurant");
        }
    }

    private void applyUpdates(Restaurant restaurant, UpdateRestaurantRequest request) {
        if (request.getName() != null) {
            restaurant.setName(request.getName());
        }
        if (request.getAddress() != null) {
            restaurant.setAddress(request.getAddress());
        }
        if (request.getPhone() != null) {
            restaurant.setPhone(request.getPhone());
        }
        if (request.getOpeningTime() != null) {
            restaurant.setOpeningTime(request.getOpeningTime());
        }
        if (request.getClosingTime() != null) {
            restaurant.setClosingTime(request.getClosingTime());
        }
    }

    private TableAvailabilityResponse buildAvailabilityForTable(DiningTable table,
            Restaurant restaurant,
            LocalDateTime dayStart,
            LocalDateTime dayEnd) {
        List<Reservation> reservations = reservationRepository.findForTableAndDate(
                table.getId(),
                dayStart,
                dayEnd);
        List<TimeSlotResponse> slots = computeAvailableSlots(table, restaurant, dayStart.toLocalDate(), reservations);
        return new TableAvailabilityResponse(table.getId(), table.getName(), table.getCapacity(), slots);
    }

    private List<TimeSlotResponse> computeAvailableSlots(DiningTable table,
            Restaurant restaurant,
            java.time.LocalDate date,
            List<Reservation> reservations) {
        LocalDateTime opening = date.atTime(restaurant.getOpeningTime());
        LocalDateTime closing = date.atTime(restaurant.getClosingTime());
        List<TimeSlotResponse> available = new ArrayList<>();
        LocalDateTime slotStart = opening;
        while (!slotStart.plus(reservationTimePolicy.slotDuration()).isAfter(closing)) {
            LocalDateTime slotEnd = reservationTimePolicy.calculateEnd(slotStart);
            if (isSlotFree(reservations, slotStart, slotEnd)) {
                available.add(new TimeSlotResponse(slotStart.toLocalTime(), slotEnd.toLocalTime()));
            }
            slotStart = slotStart.plus(reservationTimePolicy.slotDuration());
        }
        return available;
    }

    private boolean isSlotFree(List<Reservation> reservations, LocalDateTime slotStart, LocalDateTime slotEnd) {
        for (Reservation reservation : reservations) {
            if (!ACTIVE_STATUSES.contains(reservation.getStatus())) {
                continue;
            }
            boolean overlaps = reservation.getReservationStart().isBefore(slotEnd)
                    && reservation.getReservationEnd().isAfter(slotStart);
            if (overlaps) {
                return false;
            }
        }
        return true;
    }
}

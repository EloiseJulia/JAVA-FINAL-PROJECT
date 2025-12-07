package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.response.AvailabilityResponse;
import com.restaurant.reservation_api.dto.response.RestaurantResponse;
import com.restaurant.reservation_api.dto.response.TimeSlotResponse;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantOpeningHours;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantOpeningHoursRepository;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantOpeningHoursRepository openingHoursRepository;
    private final ReservationRepository reservationRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, RestaurantTableRepository tableRepository,
            RestaurantOpeningHoursRepository openingHoursRepository, ReservationRepository reservationRepository) {
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.openingHoursRepository = openingHoursRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public RestaurantResponse createRestaurant(Restaurant restaurant) {
        Restaurant saved = restaurantRepository.save(restaurant);
        return toDto(saved);
    }

    public List<RestaurantResponse> findAll() {
        return restaurantRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<RestaurantResponse> findById(Long id) {
        return restaurantRepository.findById(id).map(this::toDto);
    }

    public List<RestaurantResponse> searchByName(String name) {
        return restaurantRepository.findByNameContainingIgnoreCase(name).stream().map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<RestaurantResponse.TableInfo> listTables(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId).stream()
                .map(t -> new RestaurantResponse.TableInfo(t.getId(), t.getTableNumber(), t.getCapacity()))
                .collect(Collectors.toList());
    }

    @Transactional
    public RestaurantResponse.TableInfo addTable(Long restaurantId, RestaurantTable table) {
        Restaurant r = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));
        table.setRestaurant(r);
        RestaurantTable saved = tableRepository.save(table);
        return new RestaurantResponse.TableInfo(saved.getId(), saved.getTableNumber(), saved.getCapacity());
    }

    @Transactional
    public void deleteRestaurant(Long id) {
        restaurantRepository.deleteById(id);
    }

    private RestaurantResponse toDto(Restaurant r) {
        RestaurantResponse resp = new RestaurantResponse();
        resp.setId(r.getId());
        resp.setName(r.getName());
        resp.setAddress(r.getAddress());
        resp.setPhoneNumber(r.getPhoneNumber());
        resp.setDescription(r.getDescription());
        resp.setCreatedAt(r.getCreatedAt());
        resp.setUpdatedAt(r.getUpdatedAt());

        List<RestaurantResponse.TableInfo> tables = tableRepository.findByRestaurantId(r.getId()).stream()
                .map(t -> new RestaurantResponse.TableInfo(t.getId(), t.getTableNumber(), t.getCapacity()))
                .collect(Collectors.toList());
        resp.setTables(tables);

        List<RestaurantOpeningHours> hours = openingHoursRepository.findByRestaurantId(r.getId());
        List<RestaurantResponse.OpeningHoursInfo> oh = hours.stream()
                .map(h -> new RestaurantResponse.OpeningHoursInfo(h.getDayOfWeek().toString(),
                        h.getOpenTime().toString(), h.getCloseTime().toString(), h.getIsHoliday(), h.getHolidayName()))
                .collect(Collectors.toList());
        resp.setOpeningHours(oh);

        return resp;
    }

    @Transactional
    public RestaurantResponse.OpeningHoursInfo addOpeningHours(Long restaurantId, RestaurantOpeningHours openingHours) {
        Restaurant r = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));
        openingHours.setRestaurant(r);
        RestaurantOpeningHours saved = openingHoursRepository.save(openingHours);
        return new RestaurantResponse.OpeningHoursInfo(
                saved.getDayOfWeek().toString(),
                saved.getOpenTime().toString(),
                saved.getCloseTime().toString(),
                saved.getIsHoliday(),
                saved.getHolidayName());
    }

    public List<RestaurantResponse.OpeningHoursInfo> listOpeningHours(Long restaurantId) {
        return openingHoursRepository.findByRestaurantId(restaurantId).stream()
                .map(h -> new RestaurantResponse.OpeningHoursInfo(
                        h.getDayOfWeek().toString(),
                        h.getOpenTime().toString(),
                        h.getCloseTime().toString(),
                        h.getIsHoliday(),
                        h.getHolidayName()))
                .collect(Collectors.toList());
    }

    /**
     * Get availability for a restaurant on a specific date.
     */
    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date, Integer numberOfGuests,
            Integer durationMinutes) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        AvailabilityResponse response = new AvailabilityResponse(
                restaurantId,
                restaurant.getName(),
                date.toString(),
                numberOfGuests,
                durationMinutes);

        // Get tables that can accommodate the party size
        List<RestaurantTable> suitableTables = tableRepository.findByRestaurantId(restaurantId).stream()
                .filter(t -> t.getCapacity() >= numberOfGuests)
                .collect(Collectors.toList());

        // Get opening hours for the day
        Optional<RestaurantOpeningHours> hoursOpt = openingHoursRepository
                .findByRestaurantIdAndDayOfWeek(restaurantId, date.getDayOfWeek());

        if (hoursOpt.isEmpty() || suitableTables.isEmpty()) {
            response.setTimeSlots(new ArrayList<>());
            response.setTotalAvailableSlots(0);
            response.setRecommendedSlots(0);
            return response;
        }

        RestaurantOpeningHours hours = hoursOpt.get();
        LocalTime openTime = hours.getOpenTime();
        LocalTime closeTime = hours.getCloseTime();

        // Get existing reservations for the date
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        List<Reservation> existingReservations = reservationRepository
                .findByRestaurantIdAndStartTimeBetween(restaurantId, dayStart, dayEnd).stream()
                .filter(r -> r.getStatus() == Reservation.Status.CONFIRMED
                        || r.getStatus() == Reservation.Status.PENDING)
                .collect(Collectors.toList());

        // Generate time slots (every 30 minutes)
        List<TimeSlotResponse> timeSlots = new ArrayList<>();
        LocalTime slotTime = openTime;
        int slotDurationMinutes = 30;

        while (slotTime.plusMinutes(durationMinutes).compareTo(closeTime) <= 0) {
            LocalDateTime slotStart = date.atTime(slotTime);
            LocalDateTime slotEnd = slotStart.plusMinutes(durationMinutes);

            // Count available tables for this slot
            int availableTables = 0;
            for (RestaurantTable table : suitableTables) {
                boolean isAvailable = true;
                for (Reservation res : existingReservations) {
                    // Check if this reservation uses this table
                    boolean usesTable = res.getTables().stream()
                            .anyMatch(t -> t.getId().equals(table.getId()));
                    if (usesTable) {
                        // Check for overlap
                        if (slotStart.isBefore(res.getEndTime()) && slotEnd.isAfter(res.getStartTime())) {
                            isAvailable = false;
                            break;
                        }
                    }
                }
                if (isAvailable) {
                    availableTables++;
                }
            }

            if (availableTables > 0) {
                TimeSlotResponse slot = new TimeSlotResponse();
                slot.setStartTime(slotStart);
                slot.setEndTime(slotEnd);
                slot.setAvailable(true);
                slot.setAvailableTables(availableTables);
                timeSlots.add(slot);
            }

            slotTime = slotTime.plusMinutes(slotDurationMinutes);
        }

        response.setTimeSlots(timeSlots);
        response.setTotalAvailableSlots(timeSlots.size());
        response.setRecommendedSlots(Math.min(5, timeSlots.size()));

        return response;
    }
}

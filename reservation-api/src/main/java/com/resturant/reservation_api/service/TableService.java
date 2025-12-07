package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.request.CreateTableRequest;
import com.resturant.reservation_api.dto.response.TableResponse;
import com.resturant.reservation_api.exception.ConflictException;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.Restaurant;
import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.ReservationStatus;
import com.resturant.reservation_api.model.enums.TableStatus;
import com.resturant.reservation_api.repository.ReservationRepository;
import com.resturant.reservation_api.repository.RestaurantRepository;
import com.resturant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Table management service
 */
@Service
@Transactional
public class TableService {

    private final TableRepository tableRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReservationRepository reservationRepository;

    public TableService(TableRepository tableRepository,
                        RestaurantRepository restaurantRepository,
                        ReservationRepository reservationRepository) {
        this.tableRepository = tableRepository;
        this.restaurantRepository = restaurantRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Create table
     */
    public TableResponse createTable(CreateTableRequest request) {
        // Validate restaurant exists
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", request.getRestaurantId()));

        // Check if table number already exists in this restaurant
        if (tableRepository.findByRestaurantIdAndTableNumber(
                request.getRestaurantId(), request.getTableNumber()).isPresent()) {
            throw new ConflictException(
                    "Table number " + request.getTableNumber() + 
                    " already exists in restaurant " + restaurant.getName());
        }

        Table table = new Table();
        table.setRestaurant(restaurant);
        table.setTableNumber(request.getTableNumber());
        table.setCapacity(request.getCapacity());
        table.setStatus(TableStatus.AVAILABLE);  // Available by default

        Table saved = tableRepository.save(table);
        return toResponse(saved);
    }

    /**
     * Get all tables
     */
    @Transactional(readOnly = true)
    public List<TableResponse> getAllTables() {
        List<Table> tables = tableRepository.findAll();
        return tables.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Get table by ID
     */
    @Transactional(readOnly = true)
    public TableResponse getTableById(Long id) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
        return toResponse(table);
    }

    /**
     * Get all restaurant tables
     */
    @Transactional(readOnly = true)
    public List<TableResponse> getRestaurantTables(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", restaurantId);
        }
        List<Table> tables = tableRepository.findByRestaurantId(restaurantId);
        return tables.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Get available tables
     */
    @Transactional(readOnly = true)
    public List<TableResponse> getAvailableTables(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", restaurantId);
        }
        List<Table> tables = tableRepository.findByRestaurantIdAndStatus(restaurantId, TableStatus.AVAILABLE);
        return tables.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Query tables by capacity
     */
    @Transactional(readOnly = true)
    public List<TableResponse> getTablesByCapacity(Long restaurantId, Integer minCapacity) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", restaurantId);
        }
        List<Table> tables = tableRepository.findAvailableTablesByCapacity(restaurantId, minCapacity);
        return tables.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Update table status
     */
    public TableResponse updateTableStatus(Long id, TableStatus status) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));

        table.setStatus(status);
        Table updated = tableRepository.save(table);
        return toResponse(updated);
    }

    /**
     * Delete table
     */
    public void deleteTable(Long id) {
        if (!tableRepository.existsById(id)) {
            throw new ResourceNotFoundException("Table", id);
        }

        // Check if there are active reservations
        List<Reservation> activeReservations = reservationRepository.findByTableId(id).stream()
                .filter(r -> r.getStatus() == ReservationStatus.PENDING || 
                            r.getStatus() == ReservationStatus.CONFIRMED)
                .collect(Collectors.toList());

        if (!activeReservations.isEmpty()) {
            throw new ConflictException(
                    "Cannot delete table with active reservations. Please cancel all reservations first.");
        }

        tableRepository.deleteById(id);
    }

    /**
     * Convert to response DTO
     */
    private TableResponse toResponse(Table table) {
        return new TableResponse(
                table.getId(),
                table.getTableNumber(),
                table.getCapacity(),
                table.getStatus(),
                table.getRestaurant().getId(),
                table.getRestaurant().getName()
        );
    }
}

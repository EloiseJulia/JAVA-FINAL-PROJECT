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
 * 餐桌管理服务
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
     * 创建餐桌
     */
    public TableResponse createTable(CreateTableRequest request) {
        // 验证餐厅存在
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", request.getRestaurantId()));

        // 检查餐桌号是否在该餐厅中已存在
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
        table.setStatus(TableStatus.AVAILABLE);  // 默认可用

        Table saved = tableRepository.save(table);
        return toResponse(saved);
    }

    /**
     * 获取所有餐桌
     */
    @Transactional(readOnly = true)
    public List<TableResponse> getAllTables() {
        List<Table> tables = tableRepository.findAll();
        return tables.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * 根据ID获取餐桌
     */
    @Transactional(readOnly = true)
    public TableResponse getTableById(Long id) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
        return toResponse(table);
    }

    /**
     * 获取餐厅的所有餐桌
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
     * 获取可用餐桌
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
     * 根据容量查询餐桌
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
     * 更新餐桌状态
     */
    public TableResponse updateTableStatus(Long id, TableStatus status) {
        Table table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));

        table.setStatus(status);
        Table updated = tableRepository.save(table);
        return toResponse(updated);
    }

    /**
     * 删除餐桌
     */
    public void deleteTable(Long id) {
        if (!tableRepository.existsById(id)) {
            throw new ResourceNotFoundException("Table", id);
        }

        // 检查是否有活跃的预订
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
     * 转换为响应DTO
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

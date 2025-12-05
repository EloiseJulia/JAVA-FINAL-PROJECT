package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.entity.Restaurant;
import com.restaurant.reservation_api.entity.TableEntity;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.DuplicateResourceException;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TableService {

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public TableEntity createTable(Long restaurantId, TableEntity table) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found ID: " + restaurantId));

        List<TableEntity> existingTables = tableRepository.findByRestaurantId(restaurantId);
        boolean tableNumberExists = existingTables.stream()
                .anyMatch(t -> t.getTableNumber().equals(table.getTableNumber()));

        if (tableNumberExists) {
            throw new DuplicateResourceException("Table ID " + table.getTableNumber() + " 已存在");
        }

        table.setRestaurant(restaurant);
        return tableRepository.save(table);
    }

    public TableEntity getTableById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found,ID: " + id));
    }

    public List<TableEntity> getTablesByRestaurantId(Long restaurantId) {
        return tableRepository.findByRestaurantId(restaurantId);
    }

    public List<TableEntity> getAvailableTables(Long restaurantId) {
        return tableRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId);
    }

    public List<TableEntity> findAvailableTablesForReservation(
            Long restaurantId,
            Integer partySize,
            LocalDateTime reservationTime,
            Integer slotDurationMinutes) {

        LocalDateTime endTime = reservationTime.plusMinutes(slotDurationMinutes);
        return tableRepository.findAvailableTablesForTimeSlot(
                restaurantId, partySize, reservationTime, endTime);
    }

    public TableEntity updateTable(Long id, TableEntity tableDetails) {
        TableEntity table = getTableById(id);

        if (!table.getTableNumber().equals(tableDetails.getTableNumber())) {
            List<TableEntity> existingTables = tableRepository
                    .findByRestaurantId(table.getRestaurant().getId());
            boolean tableNumberExists = existingTables.stream()
                    .anyMatch(t -> t.getTableNumber().equals(tableDetails.getTableNumber()));

            if (tableNumberExists) {
                throw new DuplicateResourceException("Table ID " + tableDetails.getTableNumber() + " 已存在");
            }
        }

        table.setTableNumber(tableDetails.getTableNumber());
        table.setDescription(tableDetails.getDescription());
        table.setCapacity(tableDetails.getCapacity());
        table.setTableType(tableDetails.getTableType());
        table.setIsAvailable(tableDetails.getIsAvailable());

        return tableRepository.save(table);
    }

    public void deleteTable(Long id) {
        TableEntity table = getTableById(id);
        tableRepository.delete(table);
    }
}

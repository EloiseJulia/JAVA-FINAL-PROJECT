package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.ReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    @Autowired private ReservationRepository reservationRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private RestaurantTableRepository tableRepo;

    
    public Reservation createReservation(ReservationRequest request) {

        
        Customer customer = customerRepo.findById(request.getCustomerId())
            .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        
        TableType neededType = determineTableType(request.getGuestCount());

        
        List<RestaurantTable> candidates = tableRepo.findByType(neededType);
        
        
        RestaurantTable selectedTable = null;

        
        for (RestaurantTable table : candidates) {
            
            if (table.getCapacity() < request.getGuestCount()) {
                continue; 
            }

            
            List<Reservation> existing = reservationRepo.findByReservationDateAndTableId(
                request.getDate(), table.getId()
            );

            if (existing.isEmpty()) { 
                selectedTable = table; 
                break;
            }
        }

        
        if (selectedTable == null) {
            throw new ConflictException("该时段已无空位");
        }

        
        Reservation res = new Reservation();
        res.setCustomer(customer);
        res.setTable(selectedTable);
        res.setReservationDate(request.getDate());
        res.setReservationTime(request.getTime());
        res.setGuestCount(request.getGuestCount());
        
        return reservationRepo.save(res);
    }

    
    private TableType determineTableType(int count) {
        if (count == 1) return TableType.BAR_SEAT;
        if (count == 2) return TableType.SMALL_TABLE;
        if (count <= 4) return TableType.STANDARD_TABLE;
        if (count <= 8) return TableType.LARGE_ROUND;
        return TableType.PRIVATE_ROOM;
    }

    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return toResponse(reservation);
    }
    
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        
        // 检查是否可以取消（这里简化处理，实际可能需要状态检查）
        reservationRepo.delete(reservation);
    }
    
    // 将 Reservation 实体转换为 ReservationResponse DTO
    public ReservationResponse toResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDate(reservation.getReservationDate());
        response.setReservationTime(reservation.getReservationTime());
        response.setGuestCount(reservation.getGuestCount());
        
        // 客户信息
        response.setCustomerId(reservation.getCustomer().getId());
        response.setCustomerName(reservation.getCustomer().getName());
        
        // 桌子信息
        response.setTableId(reservation.getTable().getId());
        response.setTableNumber(reservation.getTable().getTableNumber());
        response.setTableCapacity(reservation.getTable().getCapacity());
        
        return response;
    }
}
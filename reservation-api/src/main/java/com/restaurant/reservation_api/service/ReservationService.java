package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.ReservationRequest;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class ReservationService {

    @Autowired private ReservationRepository reservationRepo;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private RestaurantTableRepository tableRepo;

    // 核心功能：创建预订
    public Reservation createReservation(ReservationRequest request) {

        // 1. 检查顾客是否存在 (对应 Customer not found -> 404)
        Customer customer = customerRepo.findById(request.getCustomerId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "顾客不存在"));

        // 2. 自动匹配桌子类型逻辑 (之前讲过的)
        TableType neededType = determineTableType(request.getGuestCount());

        // 3. 找符合类型的桌子
        List<RestaurantTable> candidates = tableRepo.findByType(neededType);
        
        // 筛选逻辑：找一张没被预订的桌子
        RestaurantTable selectedTable = null;
        
        for (RestaurantTable table : candidates) {
            // A. 检查容量 (对应 Exceeding table capacity)
            // 其实 findByType 已经隐含了类型匹配，但为了严谨可以再校验 capacity
            if (table.getCapacity() < request.getGuestCount()) {
                continue; 
            }

            // B. 检查冲突 (对应 Double-booking)
            // 去 Repository 查一下这张桌子在这个日期有没有记录
            // (注：这里是简化版逻辑，真实情况需要精确到小时)
            List<Reservation> existing = reservationRepo.findByReservationDateAndTableId(
                request.getDate(), table.getId()
            );

            if (existing.isEmpty()) { 
                selectedTable = table; // 找到空桌子了！
                break;
            }
        }

        // 如果循环完了还没找到桌子
        if (selectedTable == null) {
            // 对应 Double-booking / No Availability -> 409 Conflict
            throw new ResponseStatusException(HttpStatus.CONFLICT, "该时段已无空位");
        }

        // 4. 保存预订 (对应 Happy Path)
        Reservation res = new Reservation();
        res.setCustomer(customer);
        res.setTable(selectedTable);
        res.setReservationDate(request.getDate());
        res.setReservationTime(request.getTime());
        res.setGuestCount(request.getGuestCount());
        
        return reservationRepo.save(res);
    }

    // 辅助方法：人数转类型
    private TableType determineTableType(int count) {
        if (count == 1) return TableType.BAR_SEAT;
        if (count == 2) return TableType.SMALL_TABLE;
        if (count <= 4) return TableType.STANDARD_TABLE;
        if (count <= 8) return TableType.LARGE_ROUND;
        return TableType.PRIVATE_ROOM;
    }
}
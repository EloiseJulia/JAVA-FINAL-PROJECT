// service/ReservationService.java（最最核心！所有业务规则都在这里）
package com.restaurant.service;

import com.restaurant.dto.request.CreateReservationRequest;
import com.restaurant.dto.response.ReservationResponse;
import com.restaurant.exception.*;
import com.restaurant.model.*;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final DiningTableRepository tableRepository;

    public ReservationResponse createReservation(CreateReservationRequest req) {
        // 1. 校验客户
        Customer customer = customerRepository.findById(req.getCustomerId())
                .orElseThrow(() -> new NotFoundException("客户不存在"));

        // 2. 校验桌子 + 人数
        DiningTable table = tableRepository.findById(req.getTableId())
                .orElseThrow(() -> new NotFoundException("桌子不存在"));

        if (req.getGuestCount() > table.getSeats()) {
            throw new ConflictException("客人数量超过桌子容量");
        }

        // 3. 不能预订过去
        if (req.getReservationDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("不能预订过去的时间");
        }

        // 4. 检查该时段是否已被预订
        boolean exists = reservationRepository
                .findByTableIdAndReservationDateAndTimeSlotAndStatusIn(
                        table.getId(),
                        req.getReservationDate(),
                        req.getTimeSlot(),
                        List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED))
                .isPresent();

        if (exists) {
            throw new ConflictException("该时段该桌子已被预订");
        }

        // 5. 创建预订
        Reservation reservation = Reservation.builder()
                .reservationDate(req.getReservationDate())
                .timeSlot(req.getTimeSlot())
                .guestCount(req.getGuestCount())
                .customer(customer)
                .table(table)
                .status(ReservationStatus.PENDING)
                .build();

        reservation = reservationRepository.save(reservation);

        String slotText = switch (req.getTimeSlot()) {
            case 0 -> "12:00-14:00";
            case 1 -> "14:00-16:00";
            case 2 -> "16:00-18:00";
            case 3 -> "18:00-20:00";
            case 4 -> "20:00-22:00";
            default -> throw new IllegalStateException();
        };

        return ReservationResponse.builder()
                .id(reservation.getId())
                .reservationDate(reservation.getReservationDate())
                .timeSlotText(slotText)
                .guestCount(reservation.getGuestCount())
                .status(reservation.getStatus().name())
                .customerId(customer.getId())
                .customerName(customer.getName())
                .tableId(table.getId())
                .tableNumber(table.getTableNumber())
                .build();
    }

    public void cancelReservation(Long id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("预订不存在"));

        if (r.getStatus() == ReservationStatus.CANCELLED || r.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("已取消或已完成的预订不能重复取消");
        }
        r.setStatus(ReservationStatus.CANCELLED);
    }

    public List<ReservationResponse> getCustomerReservations(Long customerId) {

        return List.of();
    }
}
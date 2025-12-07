package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.ReservationRequestDto;
import com.restaurant.reservation_api.dto.response.ReservationResponseDto;
import com.restaurant.reservation_api.exception.BusinessException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.TableEntityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableEntityRepository tableEntityRepository;

    public ReservationResponseDto createReservation(ReservationRequestDto dto) {
        // 验证客户存在
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + dto.getCustomerId()));

        // 验证桌子存在
        TableEntity table = tableEntityRepository.findById(dto.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with ID: " + dto.getTableId()));

        // ✅ 新增：通过桌子获取所属餐厅（用于读取动态营业时间）
        Restaurant restaurant = table.getRestaurant();
        if (restaurant == null) {
            throw new BusinessException("Table is not associated with any restaurant.");
        }

        // 校验 1: 预约时间必须是未来时间
        LocalDateTime now = LocalDateTime.now();
        if (!dto.getReservationTime().isAfter(now)) {
            throw new BusinessException("Reservation time must be in the future.");
        }

        // ✅ 校验 2: 营业时间限制 —— 从 restaurant 动态读取 openingTime / closingTime
        LocalTime reservationTime = dto.getReservationTime().toLocalTime();
        LocalTime openTime = restaurant.getOpeningTime();
        LocalTime closeTime = restaurant.getClosingTime();

        if (reservationTime.isBefore(openTime) || !reservationTime.isBefore(closeTime)) {
            throw new BusinessException(
                    String.format("Reservation must be between %s and %s for restaurant '%s'.",
                            openTime, closeTime, restaurant.getName()));
        }

        // 检查容量是否足够
        if (dto.getGuests() > table.getCapacity()) {
            throw new BusinessException("Number of guests exceeds table capacity.");
        }

        // 检查时间冲突（排除已取消/已完成的预约）
        LocalDateTime start = dto.getReservationTime();
        LocalDateTime end = start.plusHours(2); // 假设每次预约最多占用2小时

        List<ReservationStatus> cancelledStatuses = Arrays.asList(
                ReservationStatus.CANCELLED,
                ReservationStatus.COMPLETED);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                dto.getTableId(), start, end, cancelledStatuses);

        if (!conflicts.isEmpty()) {
            throw new BusinessException("The table is already reserved during the requested time.");
        }

        // 创建预约
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTableEntity(table);
        reservation.setReservationTime(dto.getReservationTime());
        reservation.setGuests(dto.getGuests());
        reservation.setStatus(ReservationStatus.PENDING);

        reservation = reservationRepository.save(reservation);
        return mapToResponseDto(reservation);
    }

    // 根据 ID 获取单个预约
    public ReservationResponseDto getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
        return mapToResponseDto(reservation);
    }

    // 根据客户 ID 获取所有预约
    public List<ReservationResponseDto> getReservationsByCustomerId(Long customerId) {
        customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        return reservationRepository.findByCustomerIdOrderByReservationTimeDesc(customerId).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    // 取消预约
    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Reservation is already cancelled.");
        }

        if (!reservation.getReservationTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Cannot cancel reservation that has already occurred or is in progress.");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    // 共用的映射方法
    private ReservationResponseDto mapToResponseDto(Reservation reservation) {
        ReservationResponseDto dto = new ReservationResponseDto();
        dto.setId(reservation.getId());
        dto.setCustomerId(reservation.getCustomer().getId());
        dto.setTableId(reservation.getTableEntity().getId());
        dto.setReservationTime(reservation.getReservationTime());
        dto.setGuests(reservation.getGuests());
        dto.setStatus(reservation.getStatus().name());
        return dto;
    }
}
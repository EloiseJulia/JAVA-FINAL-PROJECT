package com.restaurant.service;

import com.restaurant.model.Reservation;
import com.restaurant.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AvailabilityService {

    private final ReservationRepository reservationRepository;

    public AvailabilityService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    /**
     * 检查某张桌子在指定时间是否可用
     * 
     * @param tableId         桌子ID
     * @param startTime       开始时间
     * @param durationMinutes 持续时间（分钟）
     * @return true = 可用，false = 已被预约
     */
    public boolean isTableAvailable(Long tableId, LocalDateTime startTime, int durationMinutes) {
        LocalDateTime endTime = startTime.plusMinutes(durationMinutes);

        List<Reservation> conflicts = reservationRepository.findByTableIdAndDateTimeBetween(
                tableId,
                startTime.minusMinutes(durationMinutes),
                endTime.plusMinutes(durationMinutes));

        return conflicts.isEmpty();
    }
}
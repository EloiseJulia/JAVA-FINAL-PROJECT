// src/main/java/com/restaurant/service/ReservationService.java
package com.restaurant.service;

import com.restaurant.dto.ReservationDTO;
import com.restaurant.entity.Customer;
import com.restaurant.entity.Reservation;
import com.restaurant.entity.Table;
import com.restaurant.exception.BusinessRuleException;
import com.restaurant.exception.ResourceNotFoundException;
import com.restaurant.repository.CustomerRepository;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.TableRepository;
import com.restaurant.util.DateTimeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TableRepository tableRepository;

    public List<ReservationDTO> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ReservationDTO getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id " + id));
        return convertToDTO(reservation);
    }

    public ReservationDTO createReservation(ReservationDTO reservationDTO) {
        if (reservationDTO.getCustomerId() == null ||
            reservationDTO.getTableId() == null ||
            reservationDTO.getReservationTime() == null) {
            throw new BusinessRuleException("Missing required fields: customerId, tableId, reservationTime are required.");
        }
        Customer customer = customerRepository.findById(reservationDTO.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + reservationDTO.getCustomerId()));

        Table table = tableRepository.findById(reservationDTO.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id " + reservationDTO.getTableId()));

        LocalDateTime startTime = reservationDTO.getReservationTime();
        int duration = reservationDTO.getDurationMinutes() > 0 ? reservationDTO.getDurationMinutes() : 60;
        LocalDateTime endTime = startTime.plusMinutes(duration);
        reservationDTO.setDurationMinutes(duration); 

        if (!DateTimeUtils.isValidTimeSlot(startTime, reservationDTO.getDurationMinutes())) {
            throw new BusinessRuleException("Invalid time slot for reservation.");
        }
        if (reservationDTO.getNumGuests() > table.getCapacity()) {
            throw new BusinessRuleException("Number of guests exceeds table capacity.");
        }
        // 查找潜在重叠预约
        List<Reservation> potentialOverlaps = reservationRepository.findPotentialOverlaps(
                table.getId(), endTime);

        // 在Java层精确判断重叠
        List<Reservation> overlapping = potentialOverlaps.stream()
                .filter(r -> r.getReservationTime().plusMinutes(r.getDurationMinutes()).isAfter(startTime))
                .collect(Collectors.toList());

        if (!overlapping.isEmpty()) {
            throw new BusinessRuleException("Table is already reserved for the requested time slot.");
        }

        Reservation reservation = convertToEntity(reservationDTO);
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setStatus("CONFIRMED");

        return convertToDTO(reservationRepository.save(reservation));
    }

    public ReservationDTO updateReservation(Long id, ReservationDTO reservationDTO) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id " + id));

        // 如果修改桌子
        if (reservationDTO.getTableId() != null && !reservationDTO.getTableId().equals(reservation.getTable().getId())) {
            Table newTable = tableRepository.findById(reservationDTO.getTableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Table not found with id " + reservationDTO.getTableId()));
            reservation.setTable(newTable);
        }

        // 如果修改时间
        if (reservationDTO.getReservationTime() != null) {
            LocalDateTime startTime = reservationDTO.getReservationTime();
            LocalDateTime endTime = startTime.plusMinutes(
                    reservationDTO.getDurationMinutes() > 0 ? reservationDTO.getDurationMinutes() : reservation.getDurationMinutes()
            );

            // 查找潜在重叠预约
            List<Reservation> potentialOverlaps = reservationRepository.findPotentialOverlaps(
                    reservation.getTable().getId(), endTime
            );

            // 排除自己并精确判断重叠
            List<Reservation> overlapping = potentialOverlaps.stream()
                    .filter(r -> !r.getId().equals(id))
                    .filter(r -> r.getReservationTime().plusMinutes(r.getDurationMinutes()).isAfter(startTime))
                    .collect(Collectors.toList());

            if (!overlapping.isEmpty()) {
                throw new BusinessRuleException("Table is already reserved for the requested time slot.");
            }

            reservation.setReservationTime(startTime);
        }

        // 修改持续时间
        if (reservationDTO.getDurationMinutes() > 0) {
            reservation.setDurationMinutes(reservationDTO.getDurationMinutes());
        }

        // 修改状态
        if (reservationDTO.getStatus() != null) {
            reservation.setStatus(reservationDTO.getStatus());
        }

        return convertToDTO(reservationRepository.save(reservation));
    }

    public void deleteReservation(Long id) {
        boolean exists = reservationRepository.existsById(id);
        if (!exists) {
            throw new ResourceNotFoundException("Reservation not found with id " + id);
        }
        reservationRepository.deleteById(id);
    }

    private ReservationDTO convertToDTO(Reservation reservation) {
        ReservationDTO dto = new ReservationDTO();
        dto.setId(reservation.getId());
        dto.setCustomerId(reservation.getCustomer().getId());
        dto.setTableId(reservation.getTable().getId());
        dto.setReservationTime(reservation.getReservationTime());
        dto.setDurationMinutes(reservation.getDurationMinutes());
        dto.setStatus(reservation.getStatus());
        return dto;
    }

    private Reservation convertToEntity(ReservationDTO dto) {
        Reservation reservation = new Reservation();
        reservation.setReservationTime(dto.getReservationTime());
        reservation.setDurationMinutes(dto.getDurationMinutes());
        reservation.setStatus(dto.getStatus());
        return reservation;
    }
}

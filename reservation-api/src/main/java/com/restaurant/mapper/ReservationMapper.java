package com.restaurant.mapper;

import com.restaurant.dto.reservation.ReservationRequestDTO;
import com.restaurant.dto.reservation.ReservationResponseDTO;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.TableEntity;

/**
 * Mapper for converting between Reservation entity and Reservation DTOs.
 */
public class ReservationMapper {
    /** Convert Reservation entity → ReservationResponseDTO */
    public static ReservationResponseDTO toDTO(Reservation reservation) {
        if (reservation == null)
            return null;
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setId(reservation.getId());
        if (reservation.getCustomer() != null) {
            dto.setCustomerId(reservation.getCustomer().getId());
            dto.setCustomerName(reservation.getCustomer().getName());
            dto.setPhone(reservation.getCustomer().getPhone());
        }
        if (reservation.getTable() != null) {
            dto.setTableId(reservation.getTable().getId());
        }
        dto.setReservationTime(reservation.getReservationTime());
        dto.setNumberOfGuests(reservation.getNumberOfGuests());
        dto.setStatus(reservation.getStatus());
        return dto;
    }

    /**
     * Convert ReservationRequestDTO → Reservation entity.
     * Note: this method expects a resolved Customer and TableEntity (service should
     * provide them).
     */
    public static Reservation toEntity(ReservationRequestDTO dto, Customer customer, TableEntity table) {
        if (dto == null)
            return null;
        Reservation r = new Reservation();
        r.setCustomer(customer);
        r.setTable(table);
        r.setReservationTime(dto.getReservationTime());
        r.setNumberOfGuests(dto.getNumberOfGuests());
        // status will typically be set in service (e.g. PENDING or CONFIRMED)
        return r;
    }
}

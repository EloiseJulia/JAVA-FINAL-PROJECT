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
    private final ReservationRepository reservationRepo;
    private final CustomerRepository customerRepo;
    private final DiningTableRepository tableRepo;

    public ReservationResponse create(CreateReservationRequest req) {
        var customer = customerRepo.findById(req.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));
        var table = tableRepo.findById(req.getTableId())
                .orElseThrow(() -> new NotFoundException("Table not found"));

        if (req.getGuestCount() > table.getSeats())
            throw new ConflictException("Guest count exceeds table capacity");

        if (req.getReservationDate().isBefore(LocalDate.now()))
            throw new BadRequestException("Cannot book past dates");

        boolean conflict = reservationRepo.findByTableIdAndReservationDateAndTimeSlotAndStatusIn(
                table.getId(), req.getReservationDate(), req.getTimeSlot(),
                List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)).isPresent();

        if (conflict)
            throw new ConflictException("Table already booked for this slot");

        var reservation = Reservation.builder()
                .reservationDate(req.getReservationDate())
                .timeSlot(req.getTimeSlot())
                .guestCount(req.getGuestCount())
                .customer(customer)
                .table(table)
                .status(ReservationStatus.PENDING)
                .build();

        reservation = reservationRepo.save(reservation);

        String slotText = switch (req.getTimeSlot()) {
            case 0 -> "12:00-14:00";
            case 1 -> "14:00-16:00";
            case 2 -> "16:00-18:00";
            case 3 -> "18:00-20:00";
            case 4 -> "20:00-22:00";
            default -> "Unknown";
        };

        return new ReservationResponse(reservation.getId(), reservation.getReservationDate(),
                slotText, reservation.getGuestCount(), reservation.getStatus().name(), table.getId());
    }

    public void cancel(Long id) {
        var r = reservationRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));
        if (r.getStatus() == ReservationStatus.CANCELLED || r.getStatus() == ReservationStatus.COMPLETED)
            throw new ConflictException("Cannot cancel already cancelled or completed reservation");
        r.setStatus(ReservationStatus.CANCELLED);
    }
}
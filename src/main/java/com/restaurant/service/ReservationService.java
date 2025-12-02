package com.restaurant.service;

import com.restaurant.model.*;
import com.restaurant.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final AvailabilityService availabilityService;

    public ReservationService(ReservationRepository reservationRepository,
            TableRepository tableRepository,
            CustomerRepository customerRepository,
            AvailabilityService availabilityService) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.availabilityService = availabilityService;
    }

    /**
     * 创建预约
     * 
     * @param customerId     顾客ID
     * @param tableId        桌子ID
     * @param dateTime       预约时间
     * @param numberOfGuests 用餐人数
     * @return 创建的预约
     */
    public Reservation createReservation(Long customerId, Long tableId,
            LocalDateTime dateTime, int numberOfGuests) {

        if (dateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book in the past");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new IllegalArgumentException("Table not found"));

        if (numberOfGuests > table.getCapacity()) {
            throw new IllegalArgumentException("Number of guests exceeds table capacity");
        }

        if (!availabilityService.isTableAvailable(tableId, dateTime, 120)) {
            throw new IllegalStateException("Table is already booked for this time slot");
        }

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDateTime(dateTime);
        reservation.setNumberOfGuests(numberOfGuests);
        reservation.setStatus(Reservation.ReservationStatus.PENDING);

        return reservationRepository.save(reservation);
    }
}
package com.restaurant.reservation_api.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.model.CustomerModel;
import com.restaurant.reservation_api.model.ReservationModel;
import com.restaurant.reservation_api.model.TableModel;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;

import jakarta.validation.ValidationException;

@Service
public class ReservationService {
    private final ReservationRepository repository;
    private final TableRepository tableRepository;
    private final CustomerRepository customerRepository;

    public ReservationService(ReservationRepository reservationRepository,
            TableRepository tableRepository,
            CustomerRepository customerRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
    }

    public ReservationResponse createReservation(CreateReservationRequest request){
        // Date
        if(request.getDate().isBefore(LocalDate.now())){
            throw new ValidationException("Can't reserve past dates");
        }

        TableModel table = tableRepository.findById(request.getTableId())
            orElseThrow(()-> new ResourceNotFoundException("Not found the tabel with ID:"+request.getTableId()));

        CustomerModel customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(()->new ResourceNotFoundException("Not found the customer with ID: "+request.getCustomerId()));

        if(request.getGuestCount()>table.getCapacity()){
            throw new ValidationException("Guest count exceeds table's capacity");
        }
        List<ReservationModel> existingReservations = reservationRepository.findByTableIdAndReserveDate(table.getId(),request.getDate());
        if(!existingReservations.isEmpty()){
            throw new ConflictException("Table: "+table.getTableNumber()+" is be reserved in: "+request.getDate());
        }

        ReservationModel reservation = new ReservationModel();
        reservation.setDate(request.getDate());
        reservation.setTime(request.getTime());
        reservation.setGuestCount(request.getGuestCount());
        reservation.setStatus(Reservation.ReservationStatus.PENDING);
        reservation.setTable(table);
        reservation.setCustomer(customer);

        ReservationModel saveReservation = reservationRepository.save(reservation);
        return toReservationResponse(saveReservation);

        // Look the resevation
        public ReservationResponse getReservationById(Long id){
            ReservationModel reservation = reservationRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Not found the reservation with ID:"+id));
        }
    }

}

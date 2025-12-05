package com.restaurant.reservation_api.service;
import com.restaurant.reservation_api.dto.CreateReservationRequest;
import com.restaurant.reservation_api.exception.*;
import com.restaurant.reservation_api.model.*;
import com.restaurant.reservation_api.repository.RestaurantRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.TableRepository;
import com.restaurant.reservation_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import java.time.LocalTime;
import java.util.List;
@Service
public class ReservationService {
    private final ReservationRepository reservationRepo;
    private final RestaurantRepository restaurantRepo;
    private final TableRepository tableRepo;
    private final CustomerRepository customerRepo;
    public ReservationService(ReservationRepository rRepo, RestaurantRepository restRepo, TableRepository tRepo, CustomerRepository cRepo) {
        this.reservationRepo = rRepo; this.restaurantRepo = restRepo; this.tableRepo = tRepo; this.customerRepo = cRepo;
    }
    public Reservation createReservation(CreateReservationRequest req) {
        Restaurant restaurant = restaurantRepo.findById(req.getRestaurantId()).orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        Customer customer = customerRepo.findById(req.getCustomerId()).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (req.getTime().isBefore(restaurant.getOpenTime()) || req.getTime().isAfter(restaurant.getCloseTime().minusHours(2))) {
            throw new BadRequestException("Restaurant is closed at requested time");
        }
        List<TableEntity> tables = tableRepo.findByRestaurantIdAndCapacityGreaterThanEqual(restaurant.getId(), req.getPartySize());
        if (tables.isEmpty()) throw new ConflictException("No tables with sufficient capacity found");
        LocalTime reqTime = req.getTime();
        for (TableEntity table : tables) {
            if (!reservationRepo.existsConflict(table, req.getDate(), ReservationStatus.CANCELLED, reqTime.minusHours(2).plusMinutes(1), reqTime.plusHours(2).minusMinutes(1), reqTime)) {
                Reservation res = new Reservation(); res.setCustomer(customer); res.setTable(table); res.setDate(req.getDate()); res.setTime(reqTime); res.setPartySize(req.getPartySize()); res.setStatus(ReservationStatus.PENDING);
                return reservationRepo.save(res);
            }
        }
        throw new ConflictException("No tables available for this time slot");
    }
}
package com.resturant.reservation_api.service;

import com.resturant.reservation_api.dto.request.CreateReservationRequest;
import com.resturant.reservation_api.dto.request.UpdateReservationRequest;
import com.resturant.reservation_api.dto.response.ReservationResponse;
import com.resturant.reservation_api.exception.CapacityExceededException;
import com.resturant.reservation_api.exception.ConflictException;
import com.resturant.reservation_api.exception.InvalidReservationTimeException;
import com.resturant.reservation_api.exception.ResourceNotFoundException;
import com.resturant.reservation_api.exception.TableNotAvailableException;
import com.resturant.reservation_api.model.Customer;
import com.resturant.reservation_api.model.Reservation;
import com.resturant.reservation_api.model.Restaurant;
import com.resturant.reservation_api.model.Table;
import com.resturant.reservation_api.model.enums.ReservationStatus;
import com.resturant.reservation_api.repository.CustomerRepository;
import com.resturant.reservation_api.repository.ReservationRepository;
import com.resturant.reservation_api.repository.RestaurantRepository;
import com.resturant.reservation_api.repository.TableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预订管理服务 - 核心业务逻辑
 */
@Service
@Transactional
public class ReservationService {

    private static final int RESERVATION_DURATION_HOURS = 2;

    private final ReservationRepository reservationRepository;
    private final CustomerRepository customerRepository;
    private final RestaurantRepository restaurantRepository;
    private final TableRepository tableRepository;
    private final AvailabilityService availabilityService;

    public ReservationService(ReservationRepository reservationRepository,
                              CustomerRepository customerRepository,
                              RestaurantRepository restaurantRepository,
                              TableRepository tableRepository,
                              AvailabilityService availabilityService) {
        this.reservationRepository = reservationRepository;
        this.customerRepository = customerRepository;
        this.restaurantRepository = restaurantRepository;
        this.tableRepository = tableRepository;
        this.availabilityService = availabilityService;
    }

    /**
     * 创建预订
     */
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // 1. 验证客户存在
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        // 2. 验证餐厅存在
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", request.getRestaurantId()));

        // 3. 验证预订时间
        availabilityService.validateReservationTime(request.getReservationTime());

        // 4. 检查营业时间
        if (!availabilityService.isWithinOperatingHours(request.getReservationTime(), restaurant)) {
            throw new InvalidReservationTimeException("Restaurant is closed at this time");
        }

        // 5. 分配或验证餐桌
        Table table;
        if (request.getTableId() != null) {
            // 用户指定了餐桌
            table = validateAndGetTable(request.getTableId(), request.getReservationTime(), request.getPartySize());
        } else {
            // 自动分配餐桌
            table = availabilityService.findBestAvailableTable(
                    request.getRestaurantId(),
                    request.getReservationTime(),
                    request.getPartySize());
            if (table == null) {
                throw new TableNotAvailableException(
                        "No available table for party size " + request.getPartySize() +
                        " at " + request.getReservationTime());
            }
        }

        // 6. 创建预订
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setRestaurant(restaurant);
        reservation.setTable(table);
        reservation.setReservationTime(request.getReservationTime());
        reservation.setPartySize(request.getPartySize());
        reservation.setSpecialRequests(request.getSpecialRequests());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    /**
     * 获取所有预订
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        List<Reservation> reservations = reservationRepository.findAll();
        return reservations.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * 根据ID获取预订
     */
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return toResponse(reservation);
    }

    /**
     * 获取客户的所有预订
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", customerId);
        }
        List<Reservation> reservations = reservationRepository.findByCustomerId(customerId);
        return reservations.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * 获取餐厅的所有预订
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getRestaurantReservations(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", restaurantId);
        }
        List<Reservation> reservations = reservationRepository.findByRestaurantId(restaurantId);
        return reservations.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * 更新预订
     */
    public ReservationResponse updateReservation(Long id, UpdateReservationRequest request) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        // 只能更新未完成的预订
        if (reservation.getStatus() == ReservationStatus.COMPLETED ||
            reservation.getStatus() == ReservationStatus.CANCELLED ||
            reservation.getStatus() == ReservationStatus.NO_SHOW) {
            throw new ConflictException("Cannot update reservation with status: " + reservation.getStatus());
        }

        // 更新预订时间
        if (request.getReservationTime() != null) {
            availabilityService.validateReservationTime(request.getReservationTime());
            
            // 检查新时间是否可用
            LocalDateTime endTime = request.getReservationTime().plusHours(RESERVATION_DURATION_HOURS);
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                    reservation.getTable().getId(),
                    request.getReservationTime(),
                    endTime);
            
            // 排除当前预订本身
            conflicts = conflicts.stream()
                    .filter(r -> !r.getId().equals(id))
                    .collect(Collectors.toList());
            
            if (!conflicts.isEmpty()) {
                throw new TableNotAvailableException(
                        reservation.getTable().getId(),
                        request.getReservationTime(),
                        endTime);
            }
            
            reservation.setReservationTime(request.getReservationTime());
        }

        // 更新人数
        if (request.getPartySize() != null) {
            if (request.getPartySize() > reservation.getTable().getCapacity()) {
                throw new CapacityExceededException(
                        request.getPartySize(),
                        reservation.getTable().getCapacity());
            }
            reservation.setPartySize(request.getPartySize());
        }

        // 更新特殊要求
        if (request.getSpecialRequests() != null) {
            reservation.setSpecialRequests(request.getSpecialRequests());
        }

        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * 确认预订
     */
    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ConflictException("Can only confirm PENDING reservations");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * 取消预订
     */
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new ConflictException("Cannot cancel completed reservation");
        }
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("Reservation is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * 完成预订
     */
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Can only complete CONFIRMED reservations");
        }

        reservation.setStatus(ReservationStatus.COMPLETED);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * 标记为未出现
     */
    public ReservationResponse markAsNoShow(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new ConflictException("Can only mark CONFIRMED reservations as NO_SHOW");
        }

        reservation.setStatus(ReservationStatus.NO_SHOW);
        Reservation updated = reservationRepository.save(reservation);
        return toResponse(updated);
    }

    /**
     * 验证并获取餐桌
     */
    private Table validateAndGetTable(Long tableId, LocalDateTime reservationTime, Integer partySize) {
        Table table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table", tableId));

        // 检查容量
        if (partySize > table.getCapacity()) {
            throw new CapacityExceededException(partySize, table.getCapacity());
        }

        // 检查可用性
        if (!availabilityService.isTableAvailable(tableId, reservationTime, partySize)) {
            LocalDateTime endTime = reservationTime.plusHours(RESERVATION_DURATION_HOURS);
            throw new TableNotAvailableException(tableId, reservationTime, endTime);
        }

        return table;
    }

    /**
     * 转换为响应DTO
     */
    private ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationTime(),
                reservation.getPartySize(),
                reservation.getStatus(),
                reservation.getSpecialRequests(),
                reservation.getCustomer().getName(),
                reservation.getCustomer().getPhone(),
                reservation.getRestaurant().getName(),
                reservation.getTable().getTableNumber(),
                reservation.getCreatedAt()
        );
    }
}

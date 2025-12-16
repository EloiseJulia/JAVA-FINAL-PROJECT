package com.restaurant.reservation_api.service;

import com.restaurant.reservation_api.dto.request.CreateReservationRequest;
import com.restaurant.reservation_api.dto.response.ReservationResponse;
import com.restaurant.reservation_api.exception.ConflictException;
import com.restaurant.reservation_api.exception.ResourceNotFoundException;
import com.restaurant.reservation_api.exception.ValidationException;
import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Reservation;
import com.restaurant.reservation_api.model.ReservationStatus;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.RestaurantTable;
import com.restaurant.reservation_api.model.RoleName;
import com.restaurant.reservation_api.repository.CustomerRepository;
import com.restaurant.reservation_api.repository.ReservationRepository;
import com.restaurant.reservation_api.repository.RestaurantTableRepository;
import com.restaurant.reservation_api.security.SecurityUtils;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.restaurant.reservation_api.model.ReservationStatus.CANCELLED;
import static com.restaurant.reservation_api.model.ReservationStatus.COMPLETED;
import static com.restaurant.reservation_api.model.ReservationStatus.CONFIRMED;
import static com.restaurant.reservation_api.model.ReservationStatus.NO_SHOW;
import static com.restaurant.reservation_api.model.ReservationStatus.PENDING;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final CustomerRepository customerRepository;
    private final SecurityUtils securityUtils;

    public ReservationService(ReservationRepository reservationRepository, RestaurantTableRepository tableRepository,
            CustomerRepository customerRepository, SecurityUtils securityUtils) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.customerRepository = customerRepository;
        this.securityUtils = securityUtils;
    }

    // 常量：预订默认时长（2小时）
    private static final int RESERVATION_DURATION_HOURS = 2;

    // 创建新的预订
    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        // 从数据库加载客户和桌子实体
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));

        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + request.getTableId()));

        Restaurant restaurant = table.getRestaurant();
        
        // 权限检查：ADMIN 可创建任何预订，MANAGER 只能为自己餐厅创建，USER 只能为自己创建
        if (!securityUtils.hasRole(RoleName.ADMIN)) {
            if (securityUtils.hasRole(RoleName.MANAGER)) {
                Long managerRestaurantId = securityUtils.getCurrentRestaurantId()
                        .orElseThrow(() -> new AccessDeniedException("Manager is not assigned to a restaurant."));
                if (!restaurant.getId().equals(managerRestaurantId)) {
                    throw new AccessDeniedException("Manager can only create reservations for their assigned restaurant.");
                }
            } else {
                ensureCustomerOwnership(customer.getId());
            }
        }

        // 验证业务规则（日期不能过去、人数不超过容量、时间在营业时间内）
        validateAllBusinessRules(request, table, restaurant);
        
        // 检查重复预订（防止同一桌子在同一时间段被重复预订）
        checkDoubleBooking(table, request.getDate(), request.getTime());

        // 创建预订实体，状态设为 PENDING，保存并返回
        Reservation reservation = mapRequestToEntity(request, customer, table);
        reservation.setStatus(PENDING);
        Reservation savedReservation = reservationRepository.save(reservation);
        return mapEntityToResponse(savedReservation);
    }

    // 获取预订详细信息
    @Transactional(readOnly = true)
    public ReservationResponse getReservationDetails(Long id) {
        Reservation reservation = getReservationById(id);
        // 权限检查：ADMIN 可访问所有，MANAGER 只能访问自己餐厅的，USER 只能访问自己的
        ensureReservationAccess(reservation);
        return mapEntityToResponse(reservation);
    }

    // 取消预订（状态：PENDING/CONFIRMED → CANCELLED）
    @Transactional
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);
        // 权限检查
        ensureReservationAccess(reservation);
        
        // 验证状态：只有 PENDING 或 CONFIRMED 可以取消
        validateCancellationStatus(reservation);

        // 更新状态为 CANCELLED 并保存
        reservation.setStatus(CANCELLED);
        Reservation cancelledReservation = reservationRepository.save(reservation);

        return mapEntityToResponse(cancelledReservation);
    }

    // 确认预订（管理员/店长操作，状态：PENDING → CONFIRMED）
    @Transactional
    public ReservationResponse confirmReservation(Long id) {
        Reservation reservation = getReservationById(id);
        // 权限检查（只有 ADMIN 或 MANAGER 可以确认）
        ensureReservationAccess(reservation);
        
        // 只有 PENDING 状态的预订可以确认
        if (reservation.getStatus() != PENDING) {
            throw new ConflictException(
                    "Only PENDING reservations can be confirmed. Current status: " + reservation.getStatus());
        }
        // 状态流转：PENDING → CONFIRMED
        reservation.setStatus(CONFIRMED);
        return mapEntityToResponse(reservationRepository.save(reservation));
    }

    // 完成预订（管理员/店长操作，状态：CONFIRMED → COMPLETED）
    @Transactional
    public ReservationResponse completeReservation(Long id) {
        Reservation reservation = getReservationById(id);
        ensureReservationAccess(reservation);
        
        // 只有 CONFIRMED 状态的预订可以完成
        if (reservation.getStatus() != CONFIRMED) {
            throw new ConflictException(
                    "Only CONFIRMED reservations can be completed. Current status: " + reservation.getStatus());
        }
        // 状态流转：CONFIRMED → COMPLETED
        reservation.setStatus(COMPLETED);
        return mapEntityToResponse(reservationRepository.save(reservation));
    }

    // 标记为未到（管理员/店长操作，状态：CONFIRMED → NO_SHOW）
    @Transactional
    public ReservationResponse markNoShow(Long id) {
        Reservation reservation = getReservationById(id);
        ensureReservationAccess(reservation);
        
        // 只有 CONFIRMED 状态的预订可以标记为未到
        if (reservation.getStatus() != CONFIRMED) {
            throw new ConflictException(
                    "Only CONFIRMED reservations can be marked as no-show. Current status: " + reservation.getStatus());
        }
        // 状态流转：CONFIRMED → NO_SHOW
        reservation.setStatus(NO_SHOW);
        return mapEntityToResponse(reservationRepository.save(reservation));
    }

    // 获取客户的预订历史记录
    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservationHistory(Long customerId) {
        // 验证客户是否存在
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }
        
        // 权限检查：USER 只能查看自己的，ADMIN 和 MANAGER 有更广泛的权限
        ensureCustomerOwnership(customerId);
        
        // MANAGER 只能看到自己餐厅的预订，需要过滤
        if (securityUtils.hasRole(RoleName.MANAGER)) {
            Long managerRestaurantId = securityUtils.getCurrentRestaurantId()
                    .orElseThrow(() -> new AccessDeniedException("Manager is not assigned to a restaurant."));
            return reservationRepository.findByCustomerId(customerId).stream()
                    .filter(reservation -> reservation.getTable().getRestaurant().getId().equals(managerRestaurantId))
                    .map(this::mapEntityToResponse)
                    .collect(Collectors.toList());
        }
        
        // ADMIN 和 USER 返回所有预订
        return reservationRepository.findByCustomerId(customerId).stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());
    }

    private Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    // 验证所有业务规则（日期不能过去、人数不超过容量、时间在营业时间内）
    private void validateAllBusinessRules(CreateReservationRequest request, RestaurantTable table,
            Restaurant restaurant) {
        checkPastReservation(request.getDate(), request.getTime());
        checkCapacity(request.getNumGuests(), table.getCapacity());
        checkOpeningHours(request.getTime(), restaurant);
    }

    // 检查预订日期和时间不能是过去
    private void checkPastReservation(LocalDate date, LocalTime time) {
        if (LocalDateTime.of(date, time).isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book a reservation for a date or time in the past.");
        }
    }

    // 检查人数不能超过桌子容量
    private void checkCapacity(int numGuests, int tableCapacity) {
        if (numGuests > tableCapacity) {
            throw new ValidationException(String.format(
                    "Party size (%d) exceeds the table capacity (%d).", numGuests, tableCapacity));
        }
    }

    // 检查预订时间是否在餐厅营业时间内（开始时间 >= 开门时间，结束时间 <= 关门时间）
    private void checkOpeningHours(LocalTime time, Restaurant restaurant) {
        LocalTime requestedEndTime = time.plusHours(RESERVATION_DURATION_HOURS);
        LocalTime closingTime = restaurant.getCloseTime();
        LocalTime openingTime = restaurant.getOpenTime();

        if (time.isBefore(openingTime) || requestedEndTime.isAfter(closingTime)) {
            throw new ValidationException(String.format(
                    "Reservation time (%s) is outside of restaurant operating hours (%s - %s).",
                    time, openingTime, closingTime));
        }
    }

    // 检查重复预订（防止同一桌子在同一时间段被重复预订）
    private void checkDoubleBooking(RestaurantTable table, LocalDate date, LocalTime requestedStartTime) {
        // 计算预订结束时间（默认持续2小时）
        LocalTime requestedEndTime = requestedStartTime.plusHours(RESERVATION_DURATION_HOURS);

        // 查询该桌子在该日期的所有有效预订（PENDING 和 CONFIRMED 状态）
        List<ReservationStatus> activeStatuses = List.of(PENDING, CONFIRMED);
        List<Reservation> existingReservations = reservationRepository
                .findByTableIdAndDateAndStatusIn(table.getId(), date, activeStatuses);

        // 检查时间是否重叠：如果请求开始 < 已有结束 且 请求结束 > 已有开始，则重叠
        for (Reservation existing : existingReservations) {
            LocalTime existingStart = existing.getTime();
            LocalTime existingEnd = existingStart.plusHours(RESERVATION_DURATION_HOURS);

            if (requestedStartTime.isBefore(existingEnd) && requestedEndTime.isAfter(existingStart)) {
                throw new ConflictException("The selected table is already booked for this time slot.");
            }
        }
    }

    private void validateCancellationStatus(Reservation reservation) {
        ReservationStatus status = reservation.getStatus();
        if (status != PENDING && status != CONFIRMED) {
            throw new ConflictException(
                    "Only PENDING or CONFIRMED reservations can be cancelled. Current status: " + status);
        }
    }

    // 确保当前用户有权限访问指定的预订（ADMIN 可访问所有，MANAGER 只能访问自己餐厅的，USER 只能访问自己的）
    private void ensureReservationAccess(Reservation reservation) {
        Long restaurantId = reservation.getTable().getRestaurant().getId();
        
        if (securityUtils.hasRole(RoleName.ADMIN)) {
            return;  // ADMIN 可以访问所有预订
        }
        
        if (securityUtils.hasRole(RoleName.MANAGER)) {
            // MANAGER 只能访问自己餐厅的预订
            Long currentRestaurantId = securityUtils.getCurrentRestaurantId()
                    .orElseThrow(() -> new AccessDeniedException("Manager is not assigned to a restaurant."));
            if (!restaurantId.equals(currentRestaurantId)) {
                throw new AccessDeniedException("Manager can only access reservations from their assigned restaurant.");
            }
            return;
        }
        
        // USER 只能访问自己的预订
        Long currentCustomerId = securityUtils.getCurrentCustomerId()
                .orElseThrow(() -> new AccessDeniedException("Current user is not linked to a customer profile."));
        if (!reservation.getCustomer().getId().equals(currentCustomerId)) {
            throw new AccessDeniedException("You can only access your own reservations.");
        }
    }

    // 确保当前用户有权限访问指定客户的数据（ADMIN 和 MANAGER 有更广泛权限，USER 只能访问自己的）
    private void ensureCustomerOwnership(Long customerId) {
        if (securityUtils.hasRole(RoleName.ADMIN) || securityUtils.hasRole(RoleName.MANAGER)) {
            return;  // ADMIN 和 MANAGER 有更广泛的访问权限
        }
        
        // USER 只能访问自己的数据
        Long currentCustomerId = securityUtils.getCurrentCustomerId()
                .orElseThrow(() -> new AccessDeniedException("Current user is not linked to a customer profile."));
        if (!customerId.equals(currentCustomerId)) {
            throw new AccessDeniedException("You can only access your own reservations.");
        }
    }

    private Reservation mapRequestToEntity(CreateReservationRequest request, Customer customer, RestaurantTable table) {
        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setDate(request.getDate());
        reservation.setTime(request.getTime());
        reservation.setNumGuests(request.getNumGuests());
        return reservation;
    }

    private ReservationResponse mapEntityToResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setCustomerId(reservation.getCustomer().getId());
        response.setRestaurantId(reservation.getTable().getRestaurant().getId());
        response.setTableId(reservation.getTable().getId());
        response.setRestaurantName(reservation.getTable().getRestaurant().getName());
        response.setDate(reservation.getDate());
        response.setTime(reservation.getTime());

        response.setNumGuests(reservation.getNumGuests());

        response.setStatus(reservation.getStatus());
        return response;
    }
}
package main.java.com.restaurant.model.dto.response;

import com.restaurant.model.entity.ReservationStatus;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Data
public class ReservationResponse {
    private Long id;
    private LocalDate reservationDate;
    private LocalTime reservationTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private LocalDateTime createdAt;
    private CustomerSummaryResponse customer;
    private TableResponse table;
    private RestaurantSummaryResponse restaurant;

    public static ReservationResponse from(com.restaurant.model.entity.Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setReservationDate(reservation.getReservationDate());
        response.setReservationTime(reservation.getReservationTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setStatus(reservation.getStatus());
        response.setCreatedAt(reservation.getCreatedAt());

        // 设置顾客信息
        if (reservation.getCustomer() != null) {
            response.setCustomer(CustomerSummaryResponse.from(reservation.getCustomer()));
        }

        // 设置餐桌信息
        if (reservation.getTable() != null) {
            response.setTable(TableResponse.from(reservation.getTable()));
        }

        // 设置餐厅信息
        if (reservation.getTable() != null && reservation.getTable().getRestaurant() != null) {
            response.setRestaurant(RestaurantSummaryResponse.from(reservation.getTable().getRestaurant()));
        }

        return response;
    }
}
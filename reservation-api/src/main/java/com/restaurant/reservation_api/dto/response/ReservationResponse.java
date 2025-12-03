package com.restaurant.reservation_api.dto.response;

import com.restaurant.reservation_api.entity.Reservation;
import java.time.LocalDateTime;

public class ReservationResponse {
    private Long id;
    private LocalDateTime reservationTime;
    private Integer guestCount;
    private Reservation.Status status;
    private CustomerSummaryResponse customer; // CustomerSummaryResponse dto
    private TableResponse table; // TableResponse dto
    private RestaurantSummaryResponse restaurant; // RestaurantSummaryResponse dto

    private ReservationResponse(Builder builder) {
        this.id = builder.id;
        this.reservationTime = builder.reservationTime;
        this.guestCount = builder.guestCount;
        this.status = builder.status;
        this.customer = builder.customer;
        this.table = builder.table;
        this.restaurant = builder.restaurant;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private LocalDateTime reservationTime;
        private Integer guestCount;
        private Reservation.Status status;
        private CustomerSummaryResponse customer;
        private TableResponse table;
        private RestaurantSummaryResponse restaurant;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder reservationTime(LocalDateTime reservationTime) {
            this.reservationTime = reservationTime;
            return this;
        }

        public Builder guestCount(Integer guestCount) {
            this.guestCount = guestCount;
            return this;
        }

        public Builder status(Reservation.Status status) {
            this.status = status;
            return this;
        }

        public Builder customer(CustomerSummaryResponse customer) {
            this.customer = customer;
            return this;
        }

        public Builder table(TableResponse table) {
            this.table = table;
            return this;
        }

        public Builder restaurant(RestaurantSummaryResponse restaurant) {
            this.restaurant = restaurant;
            return this;
        }

        public ReservationResponse build() {
            return new ReservationResponse(this);
        }
    }

    // Getter
    public Long getId() {
        return id;
    }

    public LocalDateTime getReservationTime() {
        return reservationTime;
    }

    public Integer getGuestCount() {
        return guestCount;
    }

    public Reservation.Status getStatus() {
        return status;
    }

    public CustomerSummaryResponse getCustomer() {
        return customer;
    }

    public TableResponse getTable() {
        return table;
    }

    public RestaurantSummaryResponse getRestaurant() {
        return restaurant;
    }
}

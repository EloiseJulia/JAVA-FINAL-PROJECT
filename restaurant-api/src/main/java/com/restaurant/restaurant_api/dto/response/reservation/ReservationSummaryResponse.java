package com.restaurant.restaurant_api.dto.response.reservation;

import com.restaurant.restaurant_api.model.enums.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationSummaryResponse {
    private Long id;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private Integer numberOfGuests;
    private ReservationStatus status;
    private String customerName;
    private String restaurantName;

    public ReservationSummaryResponse() {
    }

    public ReservationSummaryResponse(Long id, LocalDate reservationDate, LocalTime startTime,
            Integer numberOfGuests, ReservationStatus status,
            String customerName, String restaurantName) {
        this.id = id;
        this.reservationDate = reservationDate;
        this.startTime = startTime;
        this.numberOfGuests = numberOfGuests;
        this.status = status;
        this.customerName = customerName;
        this.restaurantName = restaurantName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    // Builder class
    public static class Builder {
        private Long id;
        private LocalDate reservationDate;
        private LocalTime startTime;
        private Integer numberOfGuests;
        private ReservationStatus status;
        private String customerName;
        private String restaurantName;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder reservationDate(LocalDate reservationDate) {
            this.reservationDate = reservationDate;
            return this;
        }

        public Builder startTime(LocalTime startTime) {
            this.startTime = startTime;
            return this;
        }

        public Builder numberOfGuests(Integer numberOfGuests) {
            this.numberOfGuests = numberOfGuests;
            return this;
        }

        public Builder status(ReservationStatus status) {
            this.status = status;
            return this;
        }

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder restaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
            return this;
        }

        public ReservationSummaryResponse build() {
            return new ReservationSummaryResponse(id, reservationDate, startTime, numberOfGuests,
                    status, customerName, restaurantName);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
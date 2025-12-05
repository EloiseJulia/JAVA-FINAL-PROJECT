package com.restaurant.dto.response;

import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.model.DiningTable;
import java.util.List;
import java.util.stream.Collectors;

public class CustomerResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private List<ReservationSummary> reservations;

    public CustomerResponse() {
    }

    public CustomerResponse(Customer customer) {
        this.id = customer.getId();
        this.firstName = customer.getFirstName();
        this.lastName = customer.getLastName();
        this.email = customer.getEmail();
        this.phone = customer.getPhone();

        if (customer.getReservations() != null) {
            this.reservations = customer.getReservations().stream()
                    .map(ReservationSummary::new)
                    .collect(Collectors.toList());
        }
    }

    public static class ReservationSummary {
        private Long id;
        private java.time.LocalDateTime reservationDateTime;
        private Integer numberOfGuests;
        private String restaurantName;
        private String tableNumber;
        private Reservation.ReservationStatus status;

        public ReservationSummary() {
        }

        public ReservationSummary(Reservation reservation) {
            this.id = reservation.getId();
            this.reservationDateTime = reservation.getReservationDateTime();
            this.numberOfGuests = reservation.getNumberOfGuests();
            this.restaurantName = reservation.getRestaurant().getName();

            // 安全地获取DiningTable信息
            DiningTable table = reservation.getTable();
            if (table != null) {
                this.tableNumber = table.getTableNumber();
            } else {
                this.tableNumber = "N/A";
            }

            this.status = reservation.getStatus();
        }

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public java.time.LocalDateTime getReservationDateTime() {
            return reservationDateTime;
        }

        public void setReservationDateTime(java.time.LocalDateTime reservationDateTime) {
            this.reservationDateTime = reservationDateTime;
        }

        public Integer getNumberOfGuests() {
            return numberOfGuests;
        }

        public void setNumberOfGuests(Integer numberOfGuests) {
            this.numberOfGuests = numberOfGuests;
        }

        public String getRestaurantName() {
            return restaurantName;
        }

        public void setRestaurantName(String restaurantName) {
            this.restaurantName = restaurantName;
        }

        public String getTableNumber() {
            return tableNumber;
        }

        public void setTableNumber(String tableNumber) {
            this.tableNumber = tableNumber;
        }

        public Reservation.ReservationStatus getStatus() {
            return status;
        }

        public void setStatus(Reservation.ReservationStatus status) {
            this.status = status;
        }
    }

    // Getters and Setters for main class
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<ReservationSummary> getReservations() {
        return reservations;
    }

    public void setReservations(List<ReservationSummary> reservations) {
        this.reservations = reservations;
    }
}

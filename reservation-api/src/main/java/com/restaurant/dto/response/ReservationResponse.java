package com.restaurant.dto.response;

import com.restaurant.model.Reservation;
import com.restaurant.model.DiningTable;
import java.time.LocalDateTime;

public class ReservationResponse {

    private Long id;
    private LocalDateTime reservationDateTime;
    private Integer numberOfGuests;
    private Reservation.ReservationStatus status;
    private CustomerSummary customer;
    private TableSummary table;
    private RestaurantSummary restaurant;

    public ReservationResponse() {
    }

    public ReservationResponse(Reservation reservation) {
        this.id = reservation.getId();
        this.reservationDateTime = reservation.getReservationDateTime();
        this.numberOfGuests = reservation.getNumberOfGuests();
        this.status = reservation.getStatus();
        this.customer = new CustomerSummary(reservation.getCustomer());
        this.table = new TableSummary(reservation.getTable());
        this.restaurant = new RestaurantSummary(reservation.getRestaurant());
    }

    public static class CustomerSummary {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;

        public CustomerSummary() {
        }

        public CustomerSummary(com.restaurant.model.Customer customer) {
            this.id = customer.getId();
            this.firstName = customer.getFirstName();
            this.lastName = customer.getLastName();
            this.email = customer.getEmail();
        }

        // Getters and Setters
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
    }

    public static class TableSummary {
        private Long id;
        private String tableNumber;
        private Integer capacity;

        public TableSummary() {
        }

        public TableSummary(DiningTable table) {
            this.id = table.getId();
            this.tableNumber = table.getTableNumber();
            this.capacity = table.getCapacity();
        }

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTableNumber() {
            return tableNumber;
        }

        public void setTableNumber(String tableNumber) {
            this.tableNumber = tableNumber;
        }

        public Integer getCapacity() {
            return capacity;
        }

        public void setCapacity(Integer capacity) {
            this.capacity = capacity;
        }
    }

    public static class RestaurantSummary {
        private Long id;
        private String name;
        private String address;

        public RestaurantSummary() {
        }

        public RestaurantSummary(com.restaurant.model.Restaurant restaurant) {
            this.id = restaurant.getId();
            this.name = restaurant.getName();
            this.address = restaurant.getAddress();
        }

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }
    }

    // Getters and Setters for main class
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getReservationDateTime() {
        return reservationDateTime;
    }

    public void setReservationDateTime(LocalDateTime reservationDateTime) {
        this.reservationDateTime = reservationDateTime;
    }

    public Integer getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(Integer numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public Reservation.ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(Reservation.ReservationStatus status) {
        this.status = status;
    }

    public CustomerSummary getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerSummary customer) {
        this.customer = customer;
    }

    public TableSummary getTable() {
        return table;
    }

    public void setTable(TableSummary table) {
        this.table = table;
    }

    public RestaurantSummary getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(RestaurantSummary restaurant) {
        this.restaurant = restaurant;
    }
}

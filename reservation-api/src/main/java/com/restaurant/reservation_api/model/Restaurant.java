// src/main/java/com/restaurant/reservation_api/model/Restaurant.java
package com.restaurant.reservation_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;
    @NotBlank
    private String address;
    @NotBlank
    private String phone;

    private LocalTime openingTime = LocalTime.of(11, 0);
    private LocalTime closingTime = LocalTime.of(22, 0);

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Table> tables = new ArrayList<>();

    // getter & setter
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalTime getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(LocalTime openingTime) {
        this.openingTime = openingTime;
    }

    public LocalTime getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(LocalTime closingTime) {
        this.closingTime = closingTime;
    }

    public List<Table> getTables() {
        return tables;
    }

    public void setTables(List<Table> tables) {
        this.tables = tables;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name, address, phone;
        private LocalTime openingTime = LocalTime.of(11, 0);
        private LocalTime closingTime = LocalTime.of(22, 0);

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder openingTime(LocalTime t) {
            this.openingTime = t;
            return this;
        }

        public Builder closingTime(LocalTime t) {
            this.closingTime = t;
            return this;
        }

        public Restaurant build() {
            Restaurant r = new Restaurant();
            r.name = name;
            r.address = address;
            r.phone = phone;
            r.openingTime = openingTime;
            r.closingTime = closingTime;
            return r;
        }
    }
}
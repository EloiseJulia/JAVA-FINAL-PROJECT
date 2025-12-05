package com.restaurant.reservation_api.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "The restaurant name cannot be blank")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "The address cannot be blank")
    @Column(name = "address", nullable = false, length = 200)
    private String address;

    @NotBlank(message = "The phone number cannot be blank")
    @Pattern(regexp = "^[0-9\\-+\\s()]{8,20}$", message = "Invalid phone number format")
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Email(message = "Invalid email format")
    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "description", length = 500)
    private String description;

    @NotNull(message = "The opening time cannot be null")
    @Column(name = "opening_time", nullable = false)
    private LocalTime openingTime;

    @NotNull(message = "The closing time cannot be null")
    @Column(name = "closing_time", nullable = false)
    private LocalTime closingTime;

    @NotNull(message = "The slot duration cannot be null")
    @Column(name = "slot_duration_minutes", nullable = false)
    private Integer slotDurationMinutes;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TableEntity> tables = new ArrayList<>();

    public Restaurant() {
        this.openingTime = LocalTime.of(11, 0);
        this.closingTime = LocalTime.of(22, 0);
        this.slotDurationMinutes = 120;
    }

    public Restaurant(String name, String address, String phone) {
        this();
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    public Restaurant(String name, String address, String phone,
            LocalTime openingTime, LocalTime closingTime) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.slotDurationMinutes = 120;
    }

    // Getter和Setter方法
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Integer getSlotDurationMinutes() {
        return slotDurationMinutes;
    }

    public void setSlotDurationMinutes(Integer slotDurationMinutes) {
        this.slotDurationMinutes = slotDurationMinutes;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public List<TableEntity> getTables() {
        return tables;
    }

    public void setTables(List<TableEntity> tables) {
        this.tables = tables;
    }

    // 业务方法
    public boolean isOpenAt(LocalTime time) {
        return !time.isBefore(openingTime) && time.isBefore(closingTime);
    }

    public List<LocalTime> generateTimeSlots() {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime current = openingTime;

        while (current.isBefore(closingTime)) {
            slots.add(current);
            current = current.plusMinutes(slotDurationMinutes);
        }

        return slots;
    }

    // 验证方法
    public boolean isValidReservationTime(LocalTime reservationTime) {
        return isOpenAt(reservationTime) && isTimeSlotStart(reservationTime);
    }

    private boolean isTimeSlotStart(LocalTime time) {
        // 检查时间是否是时间槽的开始时间
        LocalTime current = openingTime;
        while (current.isBefore(closingTime)) {
            if (current.equals(time)) {
                return true;
            }
            current = current.plusMinutes(slotDurationMinutes);
        }
        return false;
    }

    @Override
    public String toString() {
        return "Restaurant{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", phone='" + phone + '\'' +
                ", openingTime=" + openingTime +
                ", closingTime=" + closingTime +
                ", slotDurationMinutes=" + slotDurationMinutes +
                '}';
    }
}

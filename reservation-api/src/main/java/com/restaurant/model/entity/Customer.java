package com.restaurant.model.entity;

import com.restaurant.model.enums.ReservationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {

    public static final int MIN_NAME_LENGTH = 2;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_EMAIL_LENGTH = 100;
    public static final int MIN_PHONE_DIGITS = 10;
    public static final int MAX_PHONE_DIGITS = 15;
    public static final int PHONE_DB_LENGTH = 15;
    public static final int MAX_PREFERRED_NAME_LENGTH = 50;
    public static final int MAX_SPECIAL_REQUESTS_LENGTH = 500;
    public static final int REGULAR_CUSTOMER_VISIT_THRESHOLD = 5;

    public static final String ERROR_NAME_REQUIRED = "Name is required";
    public static final String ERROR_NAME_LENGTH_RANGE = "Name must be " + MIN_NAME_LENGTH + "-" + MAX_NAME_LENGTH + " characters";
    public static final String ERROR_EMAIL_REQUIRED = "Email is required";
    public static final String ERROR_EMAIL_FORMAT = "Invalid email format";
    public static final String ERROR_PHONE_NUMBER_FORMAT = "Phone number must be " + MIN_PHONE_DIGITS + "-" + MAX_PHONE_DIGITS + " digits";

    public static final String PHONE_PATTERN = "^\\+?[0-9]{" + MIN_PHONE_DIGITS + "," + MAX_PHONE_DIGITS + "}$";
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = ERROR_NAME_REQUIRED)
    @Size(min = MIN_NAME_LENGTH, max = MAX_NAME_LENGTH, message = ERROR_NAME_LENGTH_RANGE)
    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String name;
    
    @NotBlank(message = ERROR_EMAIL_REQUIRED)
    @Email(message = ERROR_EMAIL_FORMAT)
    @Column(nullable = false, unique = true, length = MAX_EMAIL_LENGTH)
    private String email;
    
    @Pattern(regexp = PHONE_PATTERN, message = ERROR_PHONE_NUMBER_FORMAT)
    @Column(length = PHONE_DB_LENGTH)
    private String phone;
    
    @Column(name = "preferred_name", length = MAX_PREFERRED_NAME_LENGTH)
    private String preferredName;
    
    @Column(name = "special_requests", length = MAX_SPECIAL_REQUESTS_LENGTH)
    private String specialRequests;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.REMOVE)
    private List<Reservation> reservations = new ArrayList<>();
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
    
    @Column(name = "last_visit_date")
    private java.time.LocalDate lastVisitDate;
    
    @Column(name = "total_visits", nullable = false)
    private Integer totalVisits = 0;
    
    // Constructors
    public Customer() {
        this.createdAt = java.time.LocalDateTime.now();
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    public Customer(String name, String email, String phone, String preferredName) {
        this();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.preferredName = preferredName;
    }
    
    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        this.createdAt = java.time.LocalDateTime.now();
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = java.time.LocalDateTime.now();
    }
    
    // Helper methods
    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
        reservation.setCustomer(this);
    }
    
    public void recordVisit() {
        this.totalVisits++;
        this.lastVisitDate = java.time.LocalDate.now();
    }
    
    public boolean isFirstTimeVisitor() {
        return totalVisits == 0;
    }
    
    public boolean isRegularCustomer() {
        return totalVisits >= REGULAR_CUSTOMER_VISIT_THRESHOLD;
    }
    
    public Integer getActiveReservationCount() {
        return (int) reservations.stream()
            .filter(r -> r.getStatus() == ReservationStatus.PENDING ||
                        r.getStatus() == ReservationStatus.CONFIRMED)
            .count();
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
    
    public String getPreferredName() {
        return preferredName;
    }
    
    public void setPreferredName(String preferredName) {
        this.preferredName = preferredName;
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
    
    public List<Reservation> getReservations() {
        return reservations;
    }
    
    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }
    
    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public java.time.LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public java.time.LocalDate getLastVisitDate() {
        return lastVisitDate;
    }
    
    public void setLastVisitDate(java.time.LocalDate lastVisitDate) {
        this.lastVisitDate = lastVisitDate;
    }
    
    public Integer getTotalVisits() {
        return totalVisits;
    }
    
    public void setTotalVisits(Integer totalVisits) {
        this.totalVisits = totalVisits;
    }
    
    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", totalVisits=" + totalVisits +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Customer customer = (Customer) o;
        
        if (id != null ? !id.equals(customer.id) : customer.id != null) return false;
        return email != null ? email.equals(customer.email) : customer.email == null;
    }
    
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (email != null ? email.hashCode() : 0);
        return result;
    }
}
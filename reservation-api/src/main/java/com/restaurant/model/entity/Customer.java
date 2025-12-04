package com.restaurant.model.entity;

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
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be 2-100 characters")
    @Column(nullable = false, length = 100)
    private String name;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = false, unique = true, length = 100)
    private String email;
    
    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Phone number must be 10-15 digits")
    @Column(length = 15)
    private String phone;
    
    @Column(name = "preferred_name", length = 50)
    private String preferredName;
    
    @Column(name = "special_requests", length = 500)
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
        return totalVisits >= 5; // 5次以上算常客
    }
    
    public Integer getActiveReservationCount() {
        return (int) reservations.stream()
            .filter(r -> r.getStatus() == com.restaurant.model.enums.ReservationStatus.PENDING ||
                        r.getStatus() == com.restaurant.model.enums.ReservationStatus.CONFIRMED)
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
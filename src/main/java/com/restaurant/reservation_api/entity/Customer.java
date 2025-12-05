package com.restaurant.reservation_api.entity;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.validator.constraints.Length;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.ToString;

@Table(name = "tb_customer")
@Entity
@Getter
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "customer_name")
    @Length(min = 2, max = 30, message = "Length must between 2 and 30 characters")
    private String customerName;

    @Column(name = "mobile", unique = true)
    @Pattern(regexp = "^1[0-9]{10}$", message = "Invalid China mobile number")
    private String customerMobile;

    @Column(name = "email")
    @Email(message = "Invalid email address")
    private String customerEmail;

    @OneToMany(
        mappedBy = "customer",
        cascade = {CascadeType.PERSIST, CascadeType.MERGE},
        fetch = FetchType.LAZY
    )
    @ToString.Exclude
    private List<Reservation> reservations = new ArrayList<>();
}

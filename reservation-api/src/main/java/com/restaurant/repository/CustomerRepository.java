package com.restaurant.repository;

import com.restaurant.model.Customer;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Customer entity.
 * Provides CRUD operations and custom queries for customer data access.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Find customer by email address.
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Find customer by phone number.
     */
    Optional<Customer> findByPhoneNumber(String phoneNumber);

    /**
     * Check if email already exists.
     */
    boolean existsByEmail(String email);

    /**
     * Check if phone number already exists.
     */
    boolean existsByPhoneNumber(String phoneNumber);

    /**
     * Find customers by name (case-insensitive, partial match).
     */
    List<Customer> findByNameContainingIgnoreCase(String name);

    /**
     * Find customers who have made reservations at a specific restaurant.
     */
    @Query("SELECT DISTINCT c FROM Customer c JOIN c.reservations r " +
           "WHERE r.table.restaurant.id = :restaurantId")
    List<Customer> findCustomersByRestaurant(@Param("restaurantId") Long restaurantId);

    /**
     * Find customers with reservations in specified statuses.
     */
    @Query("SELECT DISTINCT c FROM Customer c JOIN c.reservations r " +
           "WHERE r.status IN :statuses")
    List<Customer> findCustomersWithReservationStatuses(
            @Param("statuses") List<ReservationStatus> statuses);

    /**
     * Find customers with active reservations (PENDING or CONFIRMED).
     * Convenience method using default active statuses.
     */
    default List<Customer> findCustomersWithActiveReservations() {
        return findCustomersWithReservationStatuses(
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));
    }
}


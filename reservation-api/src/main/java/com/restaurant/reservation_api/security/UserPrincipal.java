package com.restaurant.reservation_api.security;

import com.restaurant.reservation_api.model.Customer;
import com.restaurant.reservation_api.model.Restaurant;
import com.restaurant.reservation_api.model.Role;
import com.restaurant.reservation_api.model.RoleName;
import com.restaurant.reservation_api.model.UserAccount;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Custom UserDetails implementation for Spring Security.
 * Wraps UserAccount entity with security-related information including roles, customer ID, and restaurant ID.
 * This class bridges between our domain model (UserAccount) and Spring Security's authentication mechanism.
 */
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final Set<RoleName> roles;
    private final Long customerId;
    private final Long restaurantId;

    private UserPrincipal(Long id, String email, String password, Set<RoleName> roles, Long customerId, Long restaurantId) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.roles = roles;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
    }

    /**
     * Factory method to create UserPrincipal from UserAccount entity.
     * Extracts roles, customer ID, and restaurant ID from the user account.
     * 
     * @param user UserAccount entity
     * @return UserPrincipal instance
     */
    public static UserPrincipal fromUser(UserAccount user) {
        Set<RoleName> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        Long linkedCustomerId = Optional.ofNullable(user.getCustomer())
                .map(Customer::getId)
                .orElse(null);
        Long linkedRestaurantId = Optional.ofNullable(user.getRestaurant())
                .map(Restaurant::getId)
                .orElse(null);
        return new UserPrincipal(user.getId(), user.getEmail(), user.getPassword(), roleNames, linkedCustomerId, linkedRestaurantId);
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public Set<RoleName> getRoles() {
        return roles;
    }

    /**
     * Convert roles to Spring Security GrantedAuthority format (ROLE_ADMIN, ROLE_USER, etc.).
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .toList();
    }

    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Username is the user's email address.
     */
    @Override
    public String getUsername() {
        return email;
    }

    // All account status checks return true (accounts are always active)
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}


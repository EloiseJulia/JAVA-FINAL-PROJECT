package com.restaurant.reservation_api.security;

import com.restaurant.reservation_api.model.RoleName;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Utility class for accessing current authenticated user information from SecurityContext.
 * Provides convenient methods to get current user ID, customer ID, restaurant ID, and check roles.
 * Used throughout the application to access authentication context in services and controllers.
 */
@Component
public class SecurityUtils {

    /**
     * Get the current authenticated user principal.
     * 
     * @return Optional containing UserPrincipal if authenticated, empty otherwise
     */
    public Optional<UserPrincipal> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
            return Optional.empty();
        }
        return Optional.of((UserPrincipal) authentication.getPrincipal());
    }

    /**
     * Get the current authenticated user's ID.
     * 
     * @return Optional containing user ID if authenticated, empty otherwise
     */
    public Optional<Long> getCurrentUserId() {
        return getCurrentUser().map(UserPrincipal::getId);
    }

    /**
     * Get the current authenticated user's customer ID.
     * Returns empty if user is not linked to a customer (e.g., admin or manager without customer profile).
     * 
     * @return Optional containing customer ID if user has customer profile, empty otherwise
     */
    public Optional<Long> getCurrentCustomerId() {
        return getCurrentUser().map(UserPrincipal::getCustomerId);
    }

    /**
     * Get the current authenticated user's restaurant ID.
     * Returns empty if user is not a manager or not linked to a restaurant.
     * 
     * @return Optional containing restaurant ID if user is a manager, empty otherwise
     */
    public Optional<Long> getCurrentRestaurantId() {
        return getCurrentUser().map(UserPrincipal::getRestaurantId);
    }

    /**
     * Check if the current authenticated user has a specific role.
     * 
     * @param role Role to check
     * @return true if user has the role, false otherwise (or if not authenticated)
     */
    public boolean hasRole(RoleName role) {
        return getCurrentUser()
                .map(user -> user.getRoles().contains(role))
                .orElse(false);
    }
}


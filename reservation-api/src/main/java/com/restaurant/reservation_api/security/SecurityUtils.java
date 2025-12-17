package com.restaurant.reservation_api.security;

import com.restaurant.reservation_api.model.RoleName;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// Security utility: get current authenticated user info from SecurityContext (userId, customerId, restaurantId, roles)
@Component
public class SecurityUtils {

    // Get current authenticated user principal
    public Optional<UserPrincipal> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
            return Optional.empty();
        }
        return Optional.of((UserPrincipal) authentication.getPrincipal());
    }

    // Get current user ID
    public Optional<Long> getCurrentUserId() {
        return getCurrentUser().map(UserPrincipal::getId);
    }

    // Get current user's customer ID (returns empty if user has no linked customer)
    public Optional<Long> getCurrentCustomerId() {
        return getCurrentUser().map(UserPrincipal::getCustomerId);
    }

    // Get current user's restaurant ID (returns empty if user is not manager or has no linked restaurant)
    public Optional<Long> getCurrentRestaurantId() {
        return getCurrentUser().map(UserPrincipal::getRestaurantId);
    }

    // Check if current user has specified role
    public boolean hasRole(RoleName role) {
        return getCurrentUser()
                .map(user -> user.getRoles().contains(role))
                .orElse(false);
    }
}


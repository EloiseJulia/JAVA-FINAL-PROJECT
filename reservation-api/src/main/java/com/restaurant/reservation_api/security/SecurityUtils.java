package com.restaurant.reservation_api.security;

import com.restaurant.reservation_api.model.RoleName;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    public Optional<UserPrincipal> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
            return Optional.empty();
        }
        return Optional.of((UserPrincipal) authentication.getPrincipal());
    }

    public Optional<Long> getCurrentUserId() {
        return getCurrentUser().map(UserPrincipal::getId);
    }

    public Optional<Long> getCurrentCustomerId() {
        return getCurrentUser().map(UserPrincipal::getCustomerId);
    }

    public Optional<Long> getCurrentRestaurantId() {
        return getCurrentUser().map(UserPrincipal::getRestaurantId);
    }

    public boolean hasRole(RoleName role) {
        return getCurrentUser()
                .map(user -> user.getRoles().contains(role))
                .orElse(false);
    }
}


package com.restaurant.reservationapi.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import static com.restaurant.reservationapi.constants.SecurityConstants.ANONYMOUS_USER;
import static com.restaurant.reservationapi.constants.SecurityConstants.ROLE_ADMIN;

/**
 * Security utility class for common authentication and authorization operations.
 * Provides reusable methods for checking user roles and retrieving current user info.
 */
@Component
public class SecurityUtils {

    /**
     * Check if the current user has ADMIN role.
     */
    public static boolean isAdmin() {
        Authentication auth = getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(ROLE_ADMIN));
    }

    /**
     * Get the username of the currently authenticated user.
     * @return username or null if not authenticated
     */
    public static String getCurrentUsername() {
        Authentication auth = getAuthentication();
        if (auth == null || !auth.isAuthenticated() || 
            ANONYMOUS_USER.equals(auth.getName())) {
            return null;
        }
        return auth.getName();
    }

    /**
     * Check if there is an authenticated (non-anonymous) user.
     */
    public static boolean isAuthenticated() {
        Authentication auth = getAuthentication();
        return auth != null && auth.isAuthenticated() && 
               !ANONYMOUS_USER.equals(auth.getName());
    }

    /**
     * Ensure the current user is authenticated.
     * @throws AccessDeniedException if not authenticated
     */
    public static void requireAuthentication() {
        if (!isAuthenticated()) {
            throw new AccessDeniedException("Access denied");
        }
    }

    /**
     * Ensure the current user is an admin.
     * @throws AccessDeniedException if not an admin
     */
    public static void requireAdmin() {
        requireAuthentication();
        if (!isAdmin()) {
            throw new AccessDeniedException("Access denied: Admin access required");
        }
    }

    /**
     * Get the current Authentication object.
     */
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}

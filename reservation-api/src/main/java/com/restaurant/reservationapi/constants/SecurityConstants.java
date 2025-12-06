package com.restaurant.reservationapi.constants;

/**
 * Constants for security and authentication.
 * Centralizes JWT and authentication-related values.
 */
public final class SecurityConstants {

    private SecurityConstants() {
        // Utility class - prevent instantiation
    }

    // -------- JWT Constants --------
    
    /**
     * Authorization header name.
     */
    public static final String AUTHORIZATION_HEADER = "Authorization";
    
    /**
     * Bearer token prefix.
     */
    public static final String BEARER_PREFIX = "Bearer ";
    
    /**
     * Length of the Bearer prefix (for substring extraction).
     */
    public static final int BEARER_PREFIX_LENGTH = 7;

    // -------- Role Constants --------
    
    /**
     * Admin role name.
     */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    
    /**
     * User role name.
     */
    public static final String ROLE_USER = "ROLE_USER";
    
    /**
     * Anonymous user identifier.
     */
    public static final String ANONYMOUS_USER = "anonymousUser";
}

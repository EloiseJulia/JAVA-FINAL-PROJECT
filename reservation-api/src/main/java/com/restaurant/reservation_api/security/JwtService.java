package com.restaurant.reservation_api.security;

import com.restaurant.reservation_api.model.RoleName;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;

/**
 * Service for JWT (JSON Web Token) operations.
 * Handles token generation, validation, and claims extraction.
 */
@Service
public class JwtService {

    private final String secret;
    private final long expirationMillis;

    public JwtService(
            @Value("${app.security.jwt.secret}") String secret,
            @Value("${app.security.jwt.expiration}") long expirationMillis) {
        this.secret = secret;
        this.expirationMillis = expirationMillis;
    }

    /**
     * Generate an access token for a user.
     * Token contains user ID, roles, customer ID (if exists), and expiration time.
     * 
     * @param userPrincipal User principal containing user information
     * @return JWT access token as string
     */
    public String generateAccessToken(UserPrincipal userPrincipal) {
        return buildToken(userPrincipal, expirationMillis, "access");
    }

    /**
     * Extract username (email) from JWT token.
     * 
     * @param token JWT token
     * @return Username (email) from token subject
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Validate if a token is valid for a given user.
     * Checks if username matches and token is not expired.
     * 
     * @param token JWT token to validate
     * @param userDetails User details to validate against
     * @return true if token is valid, false otherwise
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    /**
     * Get access token time-to-live in milliseconds.
     */
    public long getAccessTokenTtlMillis() {
        return expirationMillis;
    }

    /**
     * Extract a specific claim from token using a claims resolver function.
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Build a JWT token with user information and claims.
     * 
     * @param userPrincipal User principal containing user data
     * @param validityMillis Token validity duration in milliseconds
     * @param tokenType Token type (always "access" for access tokens)
     * @return Signed JWT token string
     */
    private String buildToken(UserPrincipal userPrincipal, long validityMillis, String tokenType) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userPrincipal.getId());
        claims.put("roles", toRoleStrings(userPrincipal.getRoles()));
        if (userPrincipal.getCustomerId() != null) {
            claims.put("customerId", userPrincipal.getCustomerId());
        }
        claims.put("tokenType", tokenType);

        Instant now = Instant.now();
        Instant expiry = now.plusMillis(validityMillis);

        return Jwts.builder()
                .claims(claims)
                .subject(userPrincipal.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extract all claims from a JWT token.
     * 
     * @param token JWT token
     * @return Claims object containing all token claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Check if a token has expired.
     * 
     * @param token JWT token to check
     * @return true if token is expired, false otherwise
     */
    private boolean isTokenExpired(String token) {
        Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration.before(new Date());
    }

    /**
     * Get the signing key for JWT token signing and verification.
     * Uses HMAC SHA algorithm with the secret key.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(encodeSecret(secret));
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Encode secret string to Base64 format.
     */
    private String encodeSecret(String value) {
        return java.util.Base64.getEncoder().encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /**
     * Convert set of RoleName enums to list of role name strings.
     */
    private List<String> toRoleStrings(Set<RoleName> roles) {
        return roles.stream().map(RoleName::name).collect(Collectors.toList());
    }
}


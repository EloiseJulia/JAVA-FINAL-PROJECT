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

// JWT token 操作服务：生成、验证和提取 token 信息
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

    // Generate access token for user (contains userId, roles, customerId, etc.)
    public String generateAccessToken(UserPrincipal userPrincipal) {
        return buildToken(userPrincipal, expirationMillis, "access");
    }

    // Extract username (email) from token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Validate if token is valid (check username matches and token not expired)
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    // Get access token expiration time (milliseconds)
    public long getAccessTokenTtlMillis() {
        return expirationMillis;
    }

    // Extract specified claim from token
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Build JWT token (contains user info and expiration time)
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

    // Extract all claims from token
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Check if token is expired
    private boolean isTokenExpired(String token) {
        Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration.before(new Date());
    }

    // Get JWT token signing key (using HMAC SHA algorithm)
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(encodeSecret(secret));
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Encode secret string to Base64 format
    private String encodeSecret(String value) {
        return java.util.Base64.getEncoder().encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    // Convert RoleName enum set to string list
    private List<String> toRoleStrings(Set<RoleName> roles) {
        return roles.stream().map(RoleName::name).collect(Collectors.toList());
    }
}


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

    // 为用户生成访问 token（包含用户ID、角色、客户ID等信息）
    public String generateAccessToken(UserPrincipal userPrincipal) {
        return buildToken(userPrincipal, expirationMillis, "access");
    }

    // 从 token 中提取用户名（邮箱）
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // 验证 token 是否有效（检查用户名是否匹配且 token 未过期）
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    // 获取访问 token 的过期时间（毫秒）
    public long getAccessTokenTtlMillis() {
        return expirationMillis;
    }

    // 从 token 中提取指定的 claim
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // 构建 JWT token（包含用户信息和过期时间）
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

    // 从 token 中提取所有 claims
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // 检查 token 是否已过期
    private boolean isTokenExpired(String token) {
        Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration.before(new Date());
    }

    // 获取 JWT token 签名密钥（使用 HMAC SHA 算法）
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(encodeSecret(secret));
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // 将密钥字符串编码为 Base64 格式
    private String encodeSecret(String value) {
        return java.util.Base64.getEncoder().encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    // 将 RoleName 枚举集合转换为字符串列表
    private List<String> toRoleStrings(Set<RoleName> roles) {
        return roles.stream().map(RoleName::name).collect(Collectors.toList());
    }
}


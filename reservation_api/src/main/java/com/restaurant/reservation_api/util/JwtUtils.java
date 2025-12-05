package com.restaurant.reservation_api.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    // ⚠️ 注意：这个密钥必须足够长（至少32个字符），实际项目中应放在配置文件里
    private static final String SECRET = "MySuperSecretKeyForRestaurantApiReservationSystem2025";
    private static final long EXPIRATION_TIME = 86400000; // 24小时 (毫秒)

    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    // 1. 生成 Token
    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // 2. 从 Token 获取用户名 (Email)
    public String getEmailFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

    // 3. 验证 Token 是否有效
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}
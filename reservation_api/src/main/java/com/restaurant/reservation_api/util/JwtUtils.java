package com.restaurant.reservation_api.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value; // 👈 导入这个
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct; // 👈 导入这个
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    // 1. 使用 @Value 注入配置文件的值
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expirationTime;

    private Key key;

    // 2. 初始化 Key (因为 secret 注入后才能使用，所以用 @PostConstruct)
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // 3. 生成 Token (去掉 static)
    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // 4. 从 Token 获取用户名 (去掉 static)
    public String getEmailFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

    // 5. 验证 Token (去掉 static)
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}
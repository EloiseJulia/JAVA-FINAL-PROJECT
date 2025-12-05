package com.restaurant.reservation_api.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // ✅ Public endpoints (无需登录)
                .requestMatchers("/").permitAll()
                .requestMatchers("/api/auth/**").permitAll() 
                .requestMatchers(HttpMethod.POST, "/api/customers").permitAll() // ⭐ 关键修复：允许注册
                .requestMatchers(HttpMethod.GET, "/api/restaurants/**").permitAll()
                .requestMatchers("/error").permitAll()
                
                // ✅ ADMIN 专属权限
                .requestMatchers(HttpMethod.PUT, "/api/reservations/*/confirm").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/reservations/*/complete").hasRole("ADMIN")
                
                // ✅ 登录用户 (USER or ADMIN)
                .requestMatchers("/api/reservations/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/customers/**").authenticated() // ⭐ GET 依然需要登录

                // ✅ 公开：查看评论 (这样还没登录的人也能看到餐厅评分)
                .requestMatchers(HttpMethod.GET, "/api/reviews/**").permitAll()

                // ✅ 登录用户：写评论
                .requestMatchers(HttpMethod.POST, "/api/reviews").authenticated()
                
                .anyRequest().authenticated()
            )
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\": \"Unauthorized - Please login first\"}");
                })
            )
            
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
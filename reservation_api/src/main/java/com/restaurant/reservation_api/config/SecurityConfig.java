package com.restaurant.reservation_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // 开发阶段禁用 CSRF
            .authorizeHttpRequests(auth -> auth
                // 允许所有人访问注册、登录、查看餐厅
                .requestMatchers("/api/customers/register", "/api/auth/**", "/api/restaurants/**").permitAll()
                // Swagger 文档放行
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/h2-console/**").permitAll()
                // 其他接口需要认证
                .anyRequest().authenticated()
            )
            // 使用 HTTP Basic 认证 (最简单的认证方式，Postman 中在 Auth 标签页选 Basic Auth 即可)
            .httpBasic(basic -> {}); 
            
            // 如果要支持 H2 Console
            http.headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
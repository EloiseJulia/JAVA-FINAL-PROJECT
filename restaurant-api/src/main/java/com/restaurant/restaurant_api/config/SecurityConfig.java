package com.restaurant.restaurant_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 禁用 CSRF（因为使用 JWT）
                .csrf(AbstractHttpConfigurer::disable)

                // 配置请求授权
                .authorizeHttpRequests(auth -> auth
                        // ======= 公开访问的端点 =======
                        .requestMatchers("/api/auth/**").permitAll() // 认证接口
                        .requestMatchers("/api/health").permitAll() // 健康检查
                        .requestMatchers("/api/public/**").permitAll() // 公共接口
                        .requestMatchers("/api/h2-console/**").permitAll() // H2 控制台
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll() // Swagger

                        // 所有其他请求需要认证
                        .anyRequest().authenticated())

                // 使用无状态会话（JWT）
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }
}
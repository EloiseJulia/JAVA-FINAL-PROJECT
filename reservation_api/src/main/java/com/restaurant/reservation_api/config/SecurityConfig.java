package com.restaurant.reservation_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod; // 👈 记得导入这个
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
            .csrf(csrf -> csrf.disable()) // 禁用 CSRF 以方便 POST 请求测试
            .authorizeHttpRequests(auth -> auth
                // ✅ 关键修复：明确放行 POST /api/customers (注册接口)
                .requestMatchers(HttpMethod.POST, "/api/customers").permitAll()
                
                // 放行餐厅相关接口 (查看餐厅、查看详情)
                .requestMatchers("/api/restaurants/**").permitAll()
                
                // 放行 H2 Console 和 Swagger 文档
                // 修改前：
                // .requestMatchers("/h2-console/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                // 👇 修改后 (加上 /swagger-ui.html)：
                .requestMatchers("/h2-console/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                
                // 🚫 其他所有接口 (如创建预订、取消、评论) 都必须登录
                .anyRequest().authenticated()
            )
            .httpBasic(basic -> {}); // 启用 Basic Auth

        // 允许 H2 Console 在 Frame 中显示
        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
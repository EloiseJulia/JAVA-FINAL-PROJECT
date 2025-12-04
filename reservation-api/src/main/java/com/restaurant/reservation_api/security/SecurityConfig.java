package com.restaurant.reservation_api.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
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

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(@Lazy JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/auth/**", "/h2-console/**").permitAll()

                    .requestMatchers(HttpMethod.POST, "/reservations").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                    .requestMatchers(HttpMethod.GET,  "/reservations/my").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                    .requestMatchers(HttpMethod.GET,  "/reservations/{id}").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                    .requestMatchers(HttpMethod.DELETE,"/reservations/{id}").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                    .requestMatchers(HttpMethod.PATCH,"/reservations/{id}/confirm").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")
                    .requestMatchers(HttpMethod.PATCH,"/reservations/{id}/complete").hasAnyAuthority("ROLE_USER","ROLE_ADMIN")

                    .requestMatchers("/reservations/**").hasAuthority("ROLE_ADMIN")

                    .requestMatchers("/reviews/**").authenticated()

                    .anyRequest().permitAll()
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
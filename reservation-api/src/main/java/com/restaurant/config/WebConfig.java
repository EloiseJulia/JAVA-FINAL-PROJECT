package com.restaurant.config;

import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        // Allow frontend (React/Vue/Angular) to access the API
        registry.addMapping("/api/**")
            .allowedOrigins(
                "http://localhost:3000",    // React default port
                "http://localhost:8081",    // Vue default port
                "http://localhost:4200"     // Angular default port
            )
            .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD")
            .allowedHeaders("*")
            .exposedHeaders("Authorization", "Content-Type", "Content-Length")
            .allowCredentials(true)
            .maxAge(3600); // 1 hour
    }
}
package com.restaurant.config;

import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    // CORS configuration constants
    private static final String API_PATH_PATTERN = "/api/**";
    private static final String LOCALHOST_REACT = "http://localhost:3000";
    private static final String LOCALHOST_VUE = "http://localhost:8081";
    private static final String LOCALHOST_ANGULAR = "http://localhost:4200";
    private static final String ALL_HEADERS = "*";
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String CONTENT_TYPE_HEADER = "Content-Type";
    private static final String CONTENT_LENGTH_HEADER = "Content-Length";
    private static final int MAX_AGE_SECONDS = 3600;
    
    // HTTP methods
    private static final String HTTP_METHOD_GET = "GET";
    private static final String HTTP_METHOD_POST = "POST";
    private static final String HTTP_METHOD_PUT = "PUT";
    private static final String HTTP_METHOD_DELETE = "DELETE";
    private static final String HTTP_METHOD_PATCH = "PATCH";
    private static final String HTTP_METHOD_OPTIONS = "OPTIONS";
    private static final String HTTP_METHOD_HEAD = "HEAD";
    
    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        // Allow frontend (React/Vue/Angular) to access the API
        registry.addMapping(API_PATH_PATTERN)
            .allowedOrigins(
                LOCALHOST_REACT,    // React default port
                LOCALHOST_VUE,      // Vue default port
                LOCALHOST_ANGULAR   // Angular default port
            )
            .allowedMethods(
                HTTP_METHOD_GET,
                HTTP_METHOD_POST,
                HTTP_METHOD_PUT,
                HTTP_METHOD_DELETE,
                HTTP_METHOD_PATCH,
                HTTP_METHOD_OPTIONS,
                HTTP_METHOD_HEAD
            )
            .allowedHeaders(ALL_HEADERS)
            .exposedHeaders(
                AUTHORIZATION_HEADER,
                CONTENT_TYPE_HEADER,
                CONTENT_LENGTH_HEADER
            )
            .allowCredentials(true)
            .maxAge(MAX_AGE_SECONDS); // 1 hour
    }
}
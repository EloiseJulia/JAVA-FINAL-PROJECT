package com.restaurant.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Restaurant Reservation API")
                .version("1.0.0")
                .description("""
                    A comprehensive REST API for managing restaurant reservations, customers, and reviews.
                    
                    ## Features
                    - 🍽️ Restaurant management and availability checking
                    - 📅 Reservation creation, viewing, and cancellation
                    - 👥 Customer registration and profile management
                    - ⭐ Review system with ratings
                    - 🔐 JWT-based authentication
                    - 🤖 Smart time slot suggestions
                    - 🎯 Automatic table assignment
                    
                    ## Authentication
                    Most endpoints require JWT authentication. Register or login to get a token, then use it in the Authorization header.
                    """)
                .contact(new Contact()
                    .name("Restaurant API Support")
                    .email("support@restaurant.com"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .servers(List.of(
                new Server().url("http://localhost:8080").description("Local Development Server")
            ))
            .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
            .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes("Bearer Authentication",
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Enter JWT token obtained from /api/auth/login or /api/auth/register")));
    }
}


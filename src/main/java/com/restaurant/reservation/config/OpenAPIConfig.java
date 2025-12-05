package com.restaurant.reservation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI reservationAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Restaurant Reservation API")
                        .description("API for managing restaurant reservations, tables, and customers.")
                        .version("1.0")
                        .contact(new Contact()
                                .name("Student 2023903690")
                                .email("student@example.com")));
    }
}


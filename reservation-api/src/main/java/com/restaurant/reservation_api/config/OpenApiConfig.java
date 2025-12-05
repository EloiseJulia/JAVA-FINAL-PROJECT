package com.restaurant.reservation_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restaurantReservationOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("Restaurant Reservation API")
                        .description("REST API for managing restaurant reservations, tables, and customers.")
                        .version("v1.0.0")
                        .contact(new Contact().name("Student 2023900899").email("student@example.com"))
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
    }
}

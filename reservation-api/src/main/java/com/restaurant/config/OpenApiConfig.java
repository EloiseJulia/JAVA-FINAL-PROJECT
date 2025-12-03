package com.restaurant.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restaurantReservationApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Restaurant Reservation API")
                        .description("API for managing restaurant reservations, customers, and reviews")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Restaurant API Support")
                                .email("support@restaurant.com")));
    }
}



package com.restaurant.reservation_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiSetup {

        @Bean
        public OpenAPI restaurantOpenAPI() {
                return new OpenAPI()
                                .info(new Info()
                                                .title("Restaurant Reservation API")
                                                .version("1.0.0")
                                                .description("Final Project API Documentation. " +
                                                                "Features include Fixed Time Slots, Smart Table Assignment, "
                                                                +
                                                                "and comprehensive DTO/Exception patterns.")
                                                .contact(new Contact()
                                                                .name("Bo Liu")));
        }
}
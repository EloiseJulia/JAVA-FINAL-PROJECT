package com.restaurant.reservationapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI (Swagger) Configuration Class
 * Customizes API documentation metadata, server endpoints, and presentation
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configures custom OpenAPI specification with project details
     * 
     * @return Customized OpenAPI instance
     */
    @Bean
    public OpenAPI customOpenAPI() {
        // Development environment server
        Server devServer = new Server();
        devServer.setUrl("http://localhost:8080");
        devServer.setDescription("Development Environment (Local Server)");

        // API contact information
        Contact contact = new Contact();
        contact.setName("Restaurant Reservation Dev Team");
        contact.setEmail("dev@reservation-api.com");
        contact.setUrl("https://github.com/reservation-system");

        // License information (Apache 2.0)
        License license = new License()
                .name("Apache License 2.0")
                .url("https://www.apache.org/licenses/LICENSE-2.0.txt");

        // API metadata assembly
        Info info = new Info()
                .title("Restaurant Reservation System API")
                .description(
                        "RESTful API for restaurant management, customer reservations, table availability checks, and review operations")
                .version("v1.0.0")
                .contact(contact)
                .license(license);

        // Return complete OpenAPI configuration
        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer));
    }
}
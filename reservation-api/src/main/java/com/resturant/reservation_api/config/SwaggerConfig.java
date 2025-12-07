package com.resturant.reservation_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger/OpenAPI configuration for API documentation
 */
@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI myOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl("http://localhost:" + serverPort);
        devServer.setDescription("Development Server");

        Contact contact = new Contact();
        contact.setEmail("restaurant@example.com");
        contact.setName("Restaurant Reservation Team");
        contact.setUrl("https://restaurant-api.example.com");

        License mitLicense = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("Restaurant Reservation API")
                .version("1.0.0")
                .contact(contact)
                .description("This API exposes endpoints to manage restaurant reservations, customers, and availability. " +
                        "It allows customers to browse restaurants, check availability, and make reservations online. " +
                        "Restaurant owners can manage their tables and track bookings.")
                .termsOfService("https://restaurant-api.example.com/terms/")
                .license(mitLicense);

        // Define tags for better organization
        Tag customerTag = new Tag()
                .name("Customer Management")
                .description("Operations related to customer management");

        Tag reservationTag = new Tag()
                .name("Reservation Management")
                .description("Operations related to reservation management");

        Tag restaurantTag = new Tag()
                .name("Restaurant Management")
                .description("Operations related to restaurant management");

        Tag tableTag = new Tag()
                .name("Table Management")
                .description("Operations related to table management");

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer))
                .tags(List.of(customerTag, reservationTag, restaurantTag, tableTag));
    }
}
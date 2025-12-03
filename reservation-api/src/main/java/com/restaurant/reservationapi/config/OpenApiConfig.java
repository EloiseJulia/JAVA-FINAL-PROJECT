package com.restaurant.reservationapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

        @Bean
        public OpenAPI customOpenAPI() {
                Server localServer = new Server();
                localServer.setUrl("http://localhost:8080");
                localServer.setDescription("Local Development Server");

                Info info = new Info()
                                .title("Restaurant Reservation API")
                                .version("1.0.0");

                return new OpenAPI()
                                .info(info)
                                .servers(List.of(localServer));
        }
}

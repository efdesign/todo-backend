package com.todoapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI todoApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Todo API")
                        .description("REST API for Todo Application - Migrated from JavaFX to Angular/Spring Boot")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Todo API Support")
                                .email("support@todoapi.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .addServersItem(new Server()
                        .url("http://localhost:9090/api/v1")
                        .description("Development server"))
                .addServersItem(new Server()
                        .url("https://api.todoapp.com/v1")
                        .description("Production server"));
    }
}
package com.todoapi.infrastructure.adapter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Database Adapter Configuration
 * Allows switching between different database implementations based on configuration
 */
@Configuration
public class DatabaseAdapterConfiguration {

    @Value("${app.database.adapter:springBoot}")
    private String activeAdapter;

    @Bean
    @Primary
    public TodoDatabaseAdapter todoDatabaseAdapter(
            SpringBootDatabaseAdapter springBootAdapter) {

        // For now, only use Spring Boot adapter until JavaFX adapter is fixed
        return springBootAdapter;
    }
}
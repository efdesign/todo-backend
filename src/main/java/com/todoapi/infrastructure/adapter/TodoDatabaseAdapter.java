package com.todoapi.infrastructure.adapter;

import com.todoapi.domain.Todo;
import java.util.List;
import java.util.Optional;

/**
 * Database adapter interface for abstracting database operations.
 * Allows switching between different database implementations (JavaFX, Spring Boot, etc.)
 */
public interface TodoDatabaseAdapter {

    /**
     * Find all todos
     */
    List<Todo> findAll();

    /**
     * Find todo by ID
     */
    Optional<Todo> findById(Long id);

    /**
     * Save a todo (insert or update)
     */
    Todo save(Todo todo);

    /**
     * Delete todo by ID
     */
    void deleteById(Long id);

    /**
     * Check if adapter is connected to database
     */
    boolean isConnected();

    /**
     * Get database type for logging/debugging
     */
    String getDatabaseType();
}
package com.todoapi.infrastructure.migration.transformer;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.migration.connector.JavaFxTodoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Transformer for converting JavaFX Todo data to Spring Boot Todo entities.
 * Handles schema differences between the two systems.
 */
@Component
public class TodoDataTransformer {
    private static final Logger log = LoggerFactory.getLogger(TodoDataTransformer.class);

    /**
     * Transform a JavaFX Todo DTO to a Spring Boot Todo entity
     *
     * Schema mapping:
     * - JavaFX.title → Spring Boot.description
     * - JavaFX.completed (INTEGER 0/1) → Spring Boot.completed (BOOLEAN)
     * - JavaFX.created_date → Spring Boot.createdAt
     * - JavaFX.updated_date → Spring Boot.updatedAt
     * - JavaFX.priority is ignored (not in Spring Boot schema)
     * - JavaFX.description is concatenated with title if present
     */
    public Todo transform(JavaFxTodoDto javaFxTodo) {
        if (javaFxTodo == null) {
            return null;
        }

        // Map title to description (main field mapping)
        String description = createDescription(javaFxTodo);

        // Convert INTEGER completed to BOOLEAN
        boolean completed = javaFxTodo.isCompleted();

        // Create Spring Boot Todo entity
        Todo springBootTodo = new Todo(description, completed);

        // Set timestamps if available
        if (javaFxTodo.getCreatedDate() != null) {
            LocalDateTime createdAt = LocalDateTime.ofInstant(javaFxTodo.getCreatedDate(), ZoneOffset.systemDefault());
            springBootTodo.setCreatedAt(createdAt);
        }

        if (javaFxTodo.getUpdatedDate() != null) {
            LocalDateTime updatedAt = LocalDateTime.ofInstant(javaFxTodo.getUpdatedDate(), ZoneOffset.systemDefault());
            springBootTodo.setUpdatedAt(updatedAt);
        }

        log.debug("Transformed JavaFX todo '{}' to Spring Boot todo '{}'",
                 javaFxTodo.getTitle(), springBootTodo.getDescription());

        return springBootTodo;
    }

    /**
     * Create the description field for Spring Boot from JavaFX data
     * Uses title as the primary description, and appends description if present
     */
    private String createDescription(JavaFxTodoDto javaFxTodo) {
        String title = javaFxTodo.getTitle();
        String description = javaFxTodo.getDescription();

        if (title == null || title.trim().isEmpty()) {
            return description != null ? description : "";
        }

        if (description == null || description.trim().isEmpty()) {
            return title;
        }

        // If both title and description exist, combine them
        return title + " - " + description;
    }

    /**
     * Validate that the transformation was successful
     */
    public boolean validateTransformation(JavaFxTodoDto source, Todo result) {
        if (source == null || result == null) {
            return false;
        }

        // Check that essential data was preserved
        String expectedDescription = createDescription(source);
        boolean descriptionMatches = expectedDescription.equals(result.getDescription());
        boolean completedMatches = source.isCompleted() == result.isCompleted();

        if (!descriptionMatches) {
            log.warn("Description mismatch: expected '{}', got '{}'",
                    expectedDescription, result.getDescription());
        }

        if (!completedMatches) {
            log.warn("Completed status mismatch: expected {}, got {}",
                    source.isCompleted(), result.isCompleted());
        }

        return descriptionMatches && completedMatches;
    }

    /**
     * Get transformation statistics/summary
     */
    public String getTransformationSummary(JavaFxTodoDto source) {
        if (source == null) {
            return "Source is null";
        }

        return String.format("JavaFX Todo: title='%s', description='%s', completed=%d, priority=%d",
                source.getTitle(), source.getDescription(),
                source.getCompleted(), source.getPriority());
    }
}
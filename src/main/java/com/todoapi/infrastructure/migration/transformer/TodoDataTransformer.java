package com.todoapi.infrastructure.migration.transformer;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.migration.connector.JavaFxTodoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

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
     * - JavaFX.title → Spring Boot.title
     * - JavaFX.completed (INTEGER 0/1) → Spring Boot.completed (INTEGER 0/1)
     * - JavaFX.created_date → Spring Boot.createdDate
     * - JavaFX.updated_date → Spring Boot.updatedDate
     * - JavaFX.priority → Spring Boot.priority
     * - JavaFX.description → Spring Boot.description
     */
    public Todo transform(JavaFxTodoDto javaFxTodo) {
        if (javaFxTodo == null) {
            return null;
        }

        // Create Spring Boot Todo entity
        Todo springBootTodo = new Todo(javaFxTodo.getTitle(), javaFxTodo.getDescription());

        // Set completed status (already integer in both schemas)
        springBootTodo.setCompleted(javaFxTodo.getCompleted());

        // Set priority
        springBootTodo.setPriority(javaFxTodo.getPriority());

        // Set timestamps if available
        if (javaFxTodo.getCreatedDate() != null) {
            LocalDateTime createdDate = LocalDateTime.ofInstant(javaFxTodo.getCreatedDate(), ZoneOffset.systemDefault());
            springBootTodo.setCreatedDate(createdDate);
        }

        if (javaFxTodo.getUpdatedDate() != null) {
            LocalDateTime updatedDate = LocalDateTime.ofInstant(javaFxTodo.getUpdatedDate(), ZoneOffset.systemDefault());
            springBootTodo.setUpdatedDate(updatedDate);
        }

        log.debug("Transformed JavaFX todo '{}' to Spring Boot todo '{}'",
                 javaFxTodo.getTitle(), springBootTodo.getTitle());

        return springBootTodo;
    }

    /**
     * Validate that the transformation was successful
     */
    public boolean validateTransformation(JavaFxTodoDto source, Todo result) {
        if (source == null || result == null) {
            return false;
        }

        // Check that essential data was preserved
        boolean titleMatches = source.getTitle() != null && source.getTitle().equals(result.getTitle());
        boolean descriptionMatches = Objects.equals(source.getDescription(), result.getDescription());
        boolean completedMatches = source.getCompleted() == result.getCompleted();
        boolean priorityMatches = source.getPriority() == result.getPriority();

        if (!titleMatches) {
            log.warn("Title mismatch: expected '{}', got '{}'",
                    source.getTitle(), result.getTitle());
        }

        if (!descriptionMatches) {
            log.warn("Description mismatch: expected '{}', got '{}'",
                    source.getDescription(), result.getDescription());
        }

        if (!completedMatches) {
            log.warn("Completed status mismatch: expected {}, got {}",
                    source.getCompleted(), result.getCompleted());
        }

        if (!priorityMatches) {
            log.warn("Priority mismatch: expected {}, got {}",
                    source.getPriority(), result.getPriority());
        }

        return titleMatches && descriptionMatches && completedMatches && priorityMatches;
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
package com.todoapi.infrastructure.migration.loader;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.repository.TodoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for loading migrated todo data into the Spring Boot database.
 * Provides transactional data insertion with rollback capabilities.
 */
@Service
public class TodoDataLoader {
    private static final Logger log = LoggerFactory.getLogger(TodoDataLoader.class);

    private final TodoRepository todoRepository;

    @Autowired
    public TodoDataLoader(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    /**
     * Load a list of todos into the database with transaction support
     */
    @Transactional
    public LoadResult loadTodos(List<Todo> todos) {
        log.info("Starting to load {} todos into Spring Boot database", todos.size());

        int successCount = 0;
        int failureCount = 0;

        for (Todo todo : todos) {
            try {
                Todo saved = todoRepository.save(todo);
                if (saved != null && saved.getId() != null) {
                    successCount++;
                    log.debug("Successfully loaded todo: {}", saved.getDescription());
                } else {
                    failureCount++;
                    log.error("Failed to load todo (save returned null): {}", todo.getDescription());
                }
            } catch (Exception e) {
                failureCount++;
                log.error("Error loading todo '{}': {}", todo.getDescription(), e.getMessage(), e);
            }
        }

        LoadResult result = new LoadResult(successCount, failureCount);
        log.info("Load completed: {}", result);

        return result;
    }

    /**
     * Load a single todo into the database
     */
    @Transactional
    public boolean loadTodo(Todo todo) {
        try {
            Todo saved = todoRepository.save(todo);
            boolean success = saved != null && saved.getId() != null;

            if (success) {
                log.debug("Successfully loaded todo: {}", saved.getDescription());
            } else {
                log.error("Failed to load todo: {}", todo.getDescription());
            }

            return success;
        } catch (Exception e) {
            log.error("Error loading todo '{}': {}", todo.getDescription(), e.getMessage(), e);
            return false;
        }
    }

    /**
     * Clear all existing todos from the database (for clean migration)
     */
    @Transactional
    public int clearExistingTodos() {
        log.info("Clearing existing todos from Spring Boot database");

        try {
            List<Todo> existingTodos = todoRepository.findAll();
            int count = existingTodos.size();

            if (count > 0) {
                todoRepository.deleteAll();
                log.info("Cleared {} existing todos from database", count);
            } else {
                log.info("No existing todos to clear");
            }

            return count;
        } catch (Exception e) {
            log.error("Error clearing existing todos: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to clear existing todos", e);
        }
    }

    /**
     * Get current count of todos in the database
     */
    public int getCurrentTodoCount() {
        try {
            return (int) todoRepository.count();
        } catch (Exception e) {
            log.error("Error getting todo count: {}", e.getMessage(), e);
            return 0;
        }
    }

    /**
     * Validate that the loaded data is correct
     */
    public ValidationResult validateLoadedData(List<Todo> expectedTodos) {
        try {
            List<Todo> actualTodos = todoRepository.findAll();

            int expectedCount = expectedTodos.size();
            int actualCount = actualTodos.size();

            boolean countMatches = expectedCount == actualCount;

            log.info("Validation: expected {} todos, found {} todos in database",
                    expectedCount, actualCount);

            return new ValidationResult(countMatches, expectedCount, actualCount);

        } catch (Exception e) {
            log.error("Error validating loaded data: {}", e.getMessage(), e);
            return new ValidationResult(false, expectedTodos.size(), 0);
        }
    }

    /**
     * Result of a data load operation
     */
    public static class LoadResult {
        private final int successCount;
        private final int failureCount;

        public LoadResult(int successCount, int failureCount) {
            this.successCount = successCount;
            this.failureCount = failureCount;
        }

        public int getSuccessCount() { return successCount; }
        public int getFailureCount() { return failureCount; }
        public int getTotalCount() { return successCount + failureCount; }
        public boolean isSuccessful() { return failureCount == 0; }
        public double getSuccessRate() {
            int total = getTotalCount();
            return total > 0 ? (double) successCount / total : 0.0;
        }

        @Override
        public String toString() {
            return String.format("LoadResult{success=%d, failed=%d, total=%d, rate=%.1f%%}",
                    successCount, failureCount, getTotalCount(), getSuccessRate() * 100);
        }
    }

    /**
     * Result of a validation operation
     */
    public static class ValidationResult {
        private final boolean successful;
        private final int expectedCount;
        private final int actualCount;

        public ValidationResult(boolean successful, int expectedCount, int actualCount) {
            this.successful = successful;
            this.expectedCount = expectedCount;
            this.actualCount = actualCount;
        }

        public boolean isSuccessful() { return successful; }
        public int getExpectedCount() { return expectedCount; }
        public int getActualCount() { return actualCount; }
        public int getDifference() { return actualCount - expectedCount; }

        @Override
        public String toString() {
            return String.format("ValidationResult{success=%s, expected=%d, actual=%d, diff=%d}",
                    successful, expectedCount, actualCount, getDifference());
        }
    }
}
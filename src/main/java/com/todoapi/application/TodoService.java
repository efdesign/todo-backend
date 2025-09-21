package com.todoapi.application;

import com.todoapi.domain.model.Todo;
import com.todoapi.infrastructure.adapter.TodoDatabaseAdapter;
import com.todoapi.infrastructure.repository.TodoRepository;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Application service for Todo operations.
 * Contains business logic and orchestrates domain operations.
 * Supports both JPA repository and JavaFX database adapter modes.
 */
@Service
@Transactional
public class TodoService {

    private static final Logger log = LoggerFactory.getLogger(TodoService.class);

    private final TodoRepository todoRepository;
    private final TodoDatabaseAdapter databaseAdapter;

    @Value("${app.database.adapter:springBoot}")
    private String activeAdapter;

    public TodoService(@NotNull TodoRepository todoRepository, TodoDatabaseAdapter databaseAdapter) {
        this.todoRepository = todoRepository;
        this.databaseAdapter = databaseAdapter;
    }

    /**
     * Check if adapter mode is active (using JavaFX database)
     */
    private boolean isAdapterMode() {
        return "javafx".equalsIgnoreCase(activeAdapter);
    }

    /**
     * Create a new todo
     */
    public @NotNull Todo createTodo(@NotNull String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Todo description cannot be null or empty");
        }
        if (description.length() > 500) {
            throw new IllegalArgumentException("Todo description cannot exceed 500 characters");
        }

        Todo todo = new Todo(description.trim());

        if (isAdapterMode()) {
            log.info("Creating todo using {} adapter: {}", databaseAdapter.getDatabaseType(), description);
            return databaseAdapter.save(todo);
        } else {
            log.info("Creating todo using JPA repository: {}", description);
            return todoRepository.save(todo);
        }
    }

    /**
     * Get all todos ordered by creation date (newest first)
     */
    @Transactional(readOnly = true)
    public @NotNull List<@NotNull Todo> getAllTodos() {
        if (isAdapterMode()) {
            log.info("Loading todos using {} adapter", databaseAdapter.getDatabaseType());
            List<Todo> todos = databaseAdapter.findAll();
            // Reverse to match the expected order (newest first)
            java.util.Collections.reverse(todos);
            return todos;
        } else {
            log.info("Loading todos using JPA repository");
            return todoRepository.findAllByOrderByCreatedAtDesc();
        }
    }

    /**
     * Get a todo by ID
     */
    @Transactional(readOnly = true)
    public @NotNull Optional<@NotNull Todo> getTodoById(@NotNull Long id) {
        if (isAdapterMode()) {
            log.info("Finding todo by ID using {} adapter: {}", databaseAdapter.getDatabaseType(), id);
            return databaseAdapter.findById(id);
        } else {
            log.info("Finding todo by ID using JPA repository: {}", id);
            return todoRepository.findById(id);
        }
    }

    /**
     * Update a todo's description
     */
    public @NotNull Todo updateTodoDescription(@NotNull Long id, @NotNull String newDescription) {
        if (newDescription == null || newDescription.trim().isEmpty()) {
            throw new IllegalArgumentException("Todo description cannot be null or empty");
        }
        if (newDescription.length() > 500) {
            throw new IllegalArgumentException("Todo description cannot exceed 500 characters");
        }

        if (isAdapterMode()) {
            log.info("Updating todo description using {} adapter: {}", databaseAdapter.getDatabaseType(), id);
            Optional<Todo> existingTodo = databaseAdapter.findById(id);
            if (existingTodo.isEmpty()) {
                throw new IllegalArgumentException("Todo not found with id: " + id);
            }
            Todo todo = existingTodo.get();
            todo.setDescription(newDescription.trim());
            return databaseAdapter.save(todo);
        } else {
            log.info("Updating todo description using JPA repository: {}", id);
            Todo todo = todoRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));

            todo.setDescription(newDescription.trim());
            return todoRepository.save(todo);
        }
    }

    /**
     * Mark a todo as completed
     */
    public @NotNull Todo markTodoAsCompleted(@NotNull Long id) {
        if (isAdapterMode()) {
            log.info("Marking todo as completed using {} adapter: {}", databaseAdapter.getDatabaseType(), id);
            Optional<Todo> todoOpt = databaseAdapter.findById(id);
            if (todoOpt.isEmpty()) {
                throw new IllegalArgumentException("Todo not found with id: " + id);
            }
            Todo todo = todoOpt.get();
            todo.markAsCompleted();
            databaseAdapter.save(todo);
            return todo;
        } else {
            log.info("Marking todo as completed using JPA repository: {}", id);
            Todo todo = todoRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));

            todo.markAsCompleted();
            return todoRepository.save(todo);
        }
    }

    /**
     * Mark a todo as incomplete
     */
    public @NotNull Todo markTodoAsIncomplete(@NotNull Long id) {
        if (isAdapterMode()) {
            log.info("Marking todo as incomplete using {} adapter: {}", databaseAdapter.getDatabaseType(), id);
            Optional<Todo> todoOpt = databaseAdapter.findById(id);
            if (todoOpt.isEmpty()) {
                throw new IllegalArgumentException("Todo not found with id: " + id);
            }
            Todo todo = todoOpt.get();
            todo.markAsIncomplete();
            databaseAdapter.save(todo);
            return todo;
        } else {
            log.info("Marking todo as incomplete using JPA repository: {}", id);
            Todo todo = todoRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));

            todo.markAsIncomplete();
            return todoRepository.save(todo);
        }
    }

    /**
     * Delete a todo
     */
    public void deleteTodo(@NotNull Long id) {
        if (isAdapterMode()) {
            log.info("Deleting todo using {} adapter: {}", databaseAdapter.getDatabaseType(), id);
            databaseAdapter.deleteById(id);
        } else {
            log.info("Deleting todo using JPA repository: {}", id);
            if (!todoRepository.existsById(id)) {
                throw new IllegalArgumentException("Todo not found with id: " + id);
            }
            todoRepository.deleteById(id);
        }
    }

    /**
     * Get todos by completion status
     */
    @Transactional(readOnly = true)
    public @NotNull List<@NotNull Todo> getTodosByCompletionStatus(boolean completed) {
        if (isAdapterMode()) {
            log.info("Getting todos by completion status using {} adapter: {}", databaseAdapter.getDatabaseType(), completed);
            return databaseAdapter.findAll().stream()
                    .filter(todo -> todo.isCompleted() == completed)
                    .toList();
        } else {
            log.info("Getting todos by completion status using JPA repository: {}", completed);
            return todoRepository.findByCompletedOrderByCreatedAtDesc(completed);
        }
    }

    /**
     * Get completion statistics
     */
    @Transactional(readOnly = true)
    public @NotNull TodoStatistics getStatistics() {
        if (isAdapterMode()) {
            log.info("Getting statistics using {} adapter", databaseAdapter.getDatabaseType());
            List<Todo> allTodos = databaseAdapter.findAll();
            long total = allTodos.size();
            long completed = allTodos.stream().mapToLong(todo -> todo.isCompleted() ? 1 : 0).sum();
            long pending = total - completed;
            return new TodoStatistics(total, completed, pending);
        } else {
            log.info("Getting statistics using JPA repository");
            long total = todoRepository.count();
            long completed = todoRepository.countByCompleted(true);
            long pending = total - completed;
            return new TodoStatistics(total, completed, pending);
        }
    }

    /**
     * Data transfer object for todo statistics
     */
    public static class TodoStatistics {
        private final long total;
        private final long completed;
        private final long pending;

        public TodoStatistics(long total, long completed, long pending) {
            this.total = total;
            this.completed = completed;
            this.pending = pending;
        }

        public long getTotal() { return total; }
        public long getCompleted() { return completed; }
        public long getPending() { return pending; }
    }
}
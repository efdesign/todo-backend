package com.todoapi.application;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.repository.TodoRepository;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Application service for Todo operations.
 * Contains business logic and orchestrates domain operations.
 */
@Service
@Transactional
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(@NotNull TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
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
        return todoRepository.save(todo);
    }

    /**
     * Get all todos ordered by creation date (newest first)
     */
    @Transactional(readOnly = true)
    public @NotNull List<@NotNull Todo> getAllTodos() {
        return todoRepository.findAll().stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .toList();
    }

    /**
     * Get a todo by ID
     */
    @Transactional(readOnly = true)
    public @NotNull Optional<@NotNull Todo> getTodoById(@NotNull Long id) {
        return todoRepository.findById(id);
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

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));

        todo.setDescription(newDescription.trim());
        return todoRepository.save(todo);
    }

    /**
     * Mark a todo as completed
     */
    public @NotNull Todo markTodoAsCompleted(@NotNull Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));

        todo.markAsCompleted();
        return todoRepository.save(todo);
    }

    /**
     * Mark a todo as incomplete
     */
    public @NotNull Todo markTodoAsIncomplete(@NotNull Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));

        todo.markAsIncomplete();
        return todoRepository.save(todo);
    }

    /**
     * Delete a todo
     */
    public void deleteTodo(@NotNull Long id) {
        if (!todoRepository.existsById(id)) {
            throw new IllegalArgumentException("Todo not found with id: " + id);
        }
        todoRepository.deleteById(id);
    }

    /**
     * Get todos by completion status
     */
    @Transactional(readOnly = true)
    public @NotNull List<@NotNull Todo> getTodosByCompletionStatus(boolean completed) {
        return todoRepository.findByCompletedOrderByCreatedAtDesc(completed);
    }

    /**
     * Get completion statistics
     */
    @Transactional(readOnly = true)
    public @NotNull TodoStatistics getStatistics() {
        long total = todoRepository.count();
        long completed = todoRepository.countByCompleted(true);
        long pending = total - completed;

        return new TodoStatistics(total, completed, pending);
    }

    /**
     * Data transfer object for todo statistics
     */
    @Schema(description = "Todo statistics information")
    public static class TodoStatistics {
        @Schema(description = "Total number of todos", example = "15")
        private final long total;
        @Schema(description = "Number of completed todos", example = "8")
        private final long completed;
        @Schema(description = "Number of pending todos", example = "7")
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
package com.todoapi.presentation;

import com.todoapi.application.TodoService;
import com.todoapi.domain.Todo;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * REST controller for Todo operations.
 * Provides HTTP endpoints for the Todo API.
 */
@RestController
@RequestMapping("/api/v1/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(@NotNull TodoService todoService) {
        this.todoService = todoService;
    }

    /**
     * Test endpoint
     */
    @GetMapping("/hello")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Test endpoint works");
    }

    /**
     * Create a new todo
     */
    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createTodo(@RequestBody CreateTodoRequest request) {
        try {
            System.out.println("POST method called!");
            System.out.println("Received request: " + request);
            Todo todo = todoService.createTodo(request.getDescription());
            return ResponseEntity.status(HttpStatus.CREATED).body(todo);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    /**
     * Get all todos
     */
    @GetMapping
    public ResponseEntity<List<Todo>> getAllTodos() {
        List<Todo> todos = todoService.getAllTodos();
        return ResponseEntity.ok(todos);
    }

    /**
     * Get a todo by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Todo> getTodoById(@PathVariable Long id) {
        return todoService.getTodoById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update a todo's description
     */
    @PutMapping("/{id}/description")
    public ResponseEntity<Todo> updateTodoDescription(
            @PathVariable Long id,
            @RequestBody UpdateDescriptionRequest request) {
        try {
            Todo todo = todoService.updateTodoDescription(id, request.getDescription());
            return ResponseEntity.ok(todo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Mark a todo as completed
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<Todo> markTodoAsCompleted(@PathVariable Long id) {
        try {
            Todo todo = todoService.markTodoAsCompleted(id);
            return ResponseEntity.ok(todo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Mark a todo as incomplete
     */
    @PutMapping("/{id}/incomplete")
    public ResponseEntity<Todo> markTodoAsIncomplete(@PathVariable Long id) {
        try {
            Todo todo = todoService.markTodoAsIncomplete(id);
            return ResponseEntity.ok(todo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Toggle a todo's completion status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Todo> toggleTodoStatus(@PathVariable Long id) {
        try {
            Todo todo = todoService.getTodoById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));

            if (todo.isCompleted()) {
                todo = todoService.markTodoAsIncomplete(id);
            } else {
                todo = todoService.markTodoAsCompleted(id);
            }

            return ResponseEntity.ok(todo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete a todo
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        try {
            todoService.deleteTodo(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get todos by completion status
     */
    @GetMapping("/status/{completed}")
    public ResponseEntity<List<Todo>> getTodosByStatus(@PathVariable boolean completed) {
        List<Todo> todos = todoService.getTodosByCompletionStatus(completed);
        return ResponseEntity.ok(todos);
    }

    /**
     * Get todo statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<TodoService.TodoStatistics> getStatistics() {
        TodoService.TodoStatistics stats = todoService.getStatistics();
        return ResponseEntity.ok(stats);
    }

    // Request DTOs
    public static class CreateTodoRequest {
        @JsonProperty("description")
        private @NotNull String description;

        public @Nullable String getDescription() { return description; }
        public void setDescription(@Nullable String description) { this.description = description; }

        @Override
        public String toString() {
            return "CreateTodoRequest{description='" + description + "'}";
        }
    }

    public static class UpdateDescriptionRequest {
        private @NotNull String description;

        public @Nullable String getDescription() { return description; }
        public void setDescription(@Nullable String description) { this.description = description; }
    }
}
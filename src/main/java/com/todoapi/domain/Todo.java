package com.todoapi.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.time.LocalDateTime;
import java.util.Objects;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Todo entity representing a task in the system.
 * This is the domain model for the Todo application.
 */
@Entity
@Table(name = "todos")
@Schema(description = "Todo item entity")
public class Todo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Unique identifier for the todo item", example = "1")
    private @Nullable Long id;

    @Column(nullable = false, length = 500)
    @Schema(description = "The todo item description", example = "Complete project documentation", maxLength = 500)
    private @NotNull String description;

    @Column(nullable = false)
    @Schema(description = "Whether the todo item is completed", example = "false")
    private boolean completed;

    @Column(name = "created_at", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "When the todo was created", example = "2025-09-21T10:30:00")
    private @NotNull LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "When the todo was last updated", example = "2025-09-21T11:45:00")
    private @NotNull LocalDateTime updatedAt;

    // Default constructor for JPA
    protected Todo() {}

    public Todo(@NotNull String description) {
        this.description = description;
        this.completed = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Todo(@NotNull String description, boolean completed) {
        this.description = description;
        this.completed = completed;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public @Nullable Long getId() {
        return id;
    }

    public @NotNull String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public @NotNull LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public @NotNull LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // Setters
    public void setId(@Nullable Long id) {
        this.id = id;
    }

    public void setDescription(@NotNull String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
        this.updatedAt = LocalDateTime.now();
    }

    public void setCreatedAt(@NotNull LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(@NotNull LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Business methods
    public void markAsCompleted() {
        setCompleted(true);
    }

    public void markAsIncomplete() {
        setCompleted(false);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Todo todo = (Todo) o;
        return Objects.equals(id, todo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Todo{" +
                "id=" + id +
                ", description='" + description + '\'' +
                ", completed=" + completed +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
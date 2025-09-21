package com.todoapi.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Todo entity representing a task in the system.
 * This matches the JavaFX database schema for seamless integration.
 */
@Entity
@Table(name = "todos")
public class Todo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private @Nullable Long id;

    @Column(nullable = false, length = 500)
    private @NotNull String title;

    @Column(length = 1000)
    private @Nullable String description;

    @Column(nullable = false)
    private int completed;

    @Column(nullable = false)
    private int priority;

    @Column(name = "created_date", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private @NotNull LocalDateTime createdDate;

    @Column(name = "updated_date", nullable = false)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private @NotNull LocalDateTime updatedDate;

    // Default constructor for JPA
    protected Todo() {}

    public Todo(@NotNull String title) {
        this.title = title;
        this.description = "";
        this.completed = 0;
        this.priority = 1;
        this.createdDate = LocalDateTime.now();
        this.updatedDate = LocalDateTime.now();
    }

    public Todo(@NotNull String title, @Nullable String description) {
        this.title = title;
        this.description = description != null ? description : "";
        this.completed = 0;
        this.priority = 1;
        this.createdDate = LocalDateTime.now();
        this.updatedDate = LocalDateTime.now();
    }

    // Getters
    public @Nullable Long getId() {
        return id;
    }

    public @NotNull String getTitle() {
        return title;
    }

    public @Nullable String getDescription() {
        return description;
    }

    public int getCompleted() {
        return completed;
    }

    public int getPriority() {
        return priority;
    }

    public @NotNull LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public @NotNull LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    // Convenience getters for boolean completed status
    public boolean isCompleted() {
        return completed == 1;
    }

    // Setters
    public void setId(@Nullable Long id) {
        this.id = id;
    }

    public void setTitle(@NotNull String title) {
        this.title = title;
        this.updatedDate = LocalDateTime.now();
    }

    public void setDescription(@Nullable String description) {
        this.description = description;
        this.updatedDate = LocalDateTime.now();
    }

    public void setCompleted(int completed) {
        this.completed = completed;
        this.updatedDate = LocalDateTime.now();
    }

    public void setPriority(int priority) {
        this.priority = priority;
        this.updatedDate = LocalDateTime.now();
    }

    public void setCreatedDate(@NotNull LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public void setUpdatedDate(@NotNull LocalDateTime updatedDate) {
        this.updatedDate = LocalDateTime.now();
    }

    // Business methods
    public void markAsCompleted() {
        setCompleted(1);
    }

    public void markAsIncomplete() {
        setCompleted(0);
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
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", completed=" + completed +
                ", priority=" + priority +
                ", createdDate=" + createdDate +
                ", updatedDate=" + updatedDate +
                '}';
    }
}
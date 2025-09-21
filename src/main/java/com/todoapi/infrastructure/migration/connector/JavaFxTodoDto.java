package com.todoapi.infrastructure.migration.connector;

import java.time.Instant;

/**
 * Data Transfer Object representing a Todo from the JavaFX database.
 * Matches the schema from JavaFX V1__Initial_schema.sql migration.
 */
public class JavaFxTodoDto {
    private final Long id;
    private final String title;
    private final String description;
    private final int completed; // 0 = false, 1 = true (INTEGER in SQLite)
    private final int priority;
    private final Instant createdDate;
    private final Instant updatedDate;

    public JavaFxTodoDto(Long id, String title, String description, int completed,
                        int priority, Instant createdDate, Instant updatedDate) {
        this.id = id;
        this.title = title != null ? title.trim() : "";
        this.description = description != null ? description.trim() : "";
        this.completed = completed;
        this.priority = priority;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
    }

    // Getters
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getCompleted() { return completed; }
    public int getPriority() { return priority; }
    public Instant getCreatedDate() { return createdDate; }
    public Instant getUpdatedDate() { return updatedDate; }

    // Convenience methods
    public boolean isCompleted() { return completed == 1; }
    public String getDisplayTitle() { return title; }

    @Override
    public String toString() {
        return "JavaFxTodoDto{" +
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
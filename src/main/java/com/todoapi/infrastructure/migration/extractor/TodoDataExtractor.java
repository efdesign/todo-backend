package com.todoapi.infrastructure.migration.extractor;

import com.todoapi.infrastructure.migration.connector.JavaFxDatabaseConnector;
import com.todoapi.infrastructure.migration.connector.JavaFxTodoDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for extracting todo data from the JavaFX SQLite database.
 * Provides methods to read all todos with proper error handling and resource management.
 */
@Service
public class TodoDataExtractor {
    private static final Logger log = LoggerFactory.getLogger(TodoDataExtractor.class);

    private final JavaFxDatabaseConnector connector;

    @Autowired
    public TodoDataExtractor(JavaFxDatabaseConnector connector) {
        this.connector = connector;
    }

    /**
     * Extract all todos from the JavaFX database
     */
    public List<JavaFxTodoDto> extractAllTodos(String dbPath) throws SQLException {
        log.info("Starting extraction of todos from JavaFX database: {}", dbPath);

        List<JavaFxTodoDto> todos = new ArrayList<>();

        try (Connection conn = connector.connect(dbPath)) {
            String sql = "SELECT id, title, description, completed, priority, created_date, updated_date FROM todos ORDER BY created_date ASC";

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    JavaFxTodoDto todo = mapResultSetToDto(rs);
                    todos.add(todo);
                }
            }
        }

        log.info("Successfully extracted {} todos from JavaFX database", todos.size());
        return todos;
    }

    /**
     * Extract all todos using the default database path
     */
    public List<JavaFxTodoDto> extractAllTodos() throws SQLException {
        return extractAllTodos(null);
    }

    /**
     * Get the count of todos in the JavaFX database
     */
    public int getTodoCount(String dbPath) throws SQLException {
        try (Connection conn = connector.connect(dbPath)) {
            String sql = "SELECT COUNT(*) FROM todos";

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        }
    }

    /**
     * Get the count of completed todos
     */
    public int getCompletedTodoCount(String dbPath) throws SQLException {
        try (Connection conn = connector.connect(dbPath)) {
            String sql = "SELECT COUNT(*) FROM todos WHERE completed = 1";

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        }
    }

    /**
     * Check if the JavaFX database is accessible and has data
     */
    public boolean isDatabaseReady(String dbPath) {
        try {
            if (!connector.databaseExists(dbPath)) {
                log.warn("JavaFX database file does not exist: {}", dbPath);
                return false;
            }

            if (!connector.hasTodosTable(dbPath)) {
                log.warn("JavaFX database does not have todos table");
                return false;
            }

            if (!connector.testConnection(dbPath)) {
                log.warn("Cannot connect to JavaFX database");
                return false;
            }

            int count = getTodoCount(dbPath);
            log.info("JavaFX database ready with {} todos", count);
            return true;

        } catch (SQLException e) {
            log.error("Error checking JavaFX database readiness: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Get database statistics
     */
    public DatabaseStatistics getStatistics(String dbPath) {
        try {
            int totalCount = getTodoCount(dbPath);
            int completedCount = getCompletedTodoCount(dbPath);
            long fileSize = connector.getDatabaseSize(dbPath);

            return new DatabaseStatistics(totalCount, completedCount, fileSize);

        } catch (SQLException e) {
            log.error("Error getting database statistics: {}", e.getMessage(), e);
            return new DatabaseStatistics(0, 0, 0);
        }
    }

    /**
     * Map a ResultSet row to a JavaFxTodoDto
     */
    private JavaFxTodoDto mapResultSetToDto(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        int completed = rs.getInt("completed");
        int priority = rs.getInt("priority");

        // Handle timestamp conversion
        Instant createdDate = null;
        Instant updatedDate = null;

        try {
            String createdStr = rs.getString("created_date");
            if (createdStr != null) {
                createdDate = Instant.parse(createdStr);
            }
        } catch (Exception e) {
            log.warn("Could not parse created_date for todo id {}: {}", id, e.getMessage());
            createdDate = Instant.now();
        }

        try {
            String updatedStr = rs.getString("updated_date");
            if (updatedStr != null) {
                updatedDate = Instant.parse(updatedStr);
            }
        } catch (Exception e) {
            log.warn("Could not parse updated_date for todo id {}: {}", id, e.getMessage());
            updatedDate = Instant.now();
        }

        return new JavaFxTodoDto(id, title, description, completed, priority, createdDate, updatedDate);
    }

    /**
     * Data class for database statistics
     */
    public static class DatabaseStatistics {
        private final int totalTodos;
        private final int completedTodos;
        private final long fileSizeBytes;

        public DatabaseStatistics(int totalTodos, int completedTodos, long fileSizeBytes) {
            this.totalTodos = totalTodos;
            this.completedTodos = completedTodos;
            this.fileSizeBytes = fileSizeBytes;
        }

        public int getTotalTodos() { return totalTodos; }
        public int getCompletedTodos() { return completedTodos; }
        public int getIncompleteTodos() { return totalTodos - completedTodos; }
        public long getFileSizeBytes() { return fileSizeBytes; }
        public double getFileSizeMB() { return fileSizeBytes / (1024.0 * 1024.0); }

        @Override
        public String toString() {
            return String.format("DatabaseStatistics{total=%d, completed=%d, incomplete=%d, size=%.2f MB}",
                    totalTodos, completedTodos, getIncompleteTodos(), getFileSizeMB());
        }
    }
}
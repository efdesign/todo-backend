package com.todoapi.infrastructure.migration.connector;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connector for connecting to the JavaFX application's SQLite database.
 * Provides connection management and utilities for accessing JavaFX todo data.
 */
@Component
public class JavaFxDatabaseConnector {
    private static final Logger log = LoggerFactory.getLogger(JavaFxDatabaseConnector.class);

    // Default path from JavaFX Configuration.getDatabaseFullPath()
    private static final String DEFAULT_JAVAFX_DB_PATH = "C:\\Users\\slaye\\todos.db";

    /**
     * Get the default JavaFX database path
     */
    public String getDefaultDatabasePath() {
        return DEFAULT_JAVAFX_DB_PATH;
    }

    /**
     * Check if the JavaFX database file exists
     */
    public boolean databaseExists(String dbPath) {
        if (dbPath == null || dbPath.trim().isEmpty()) {
            dbPath = DEFAULT_JAVAFX_DB_PATH;
        }
        File dbFile = new File(dbPath);
        boolean exists = dbFile.exists();
        log.info("JavaFX database file {}: {}", dbPath, exists ? "EXISTS" : "NOT FOUND");
        return exists;
    }

    /**
     * Create a connection to the JavaFX SQLite database
     */
    public Connection connect(String dbPath) throws SQLException {
        if (dbPath == null || dbPath.trim().isEmpty()) {
            dbPath = DEFAULT_JAVAFX_DB_PATH;
        }

        if (!databaseExists(dbPath)) {
            throw new SQLException("JavaFX database file not found: " + dbPath);
        }

        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");

            // Create connection with SQLite settings similar to JavaFX DatabaseManager
            String url = "jdbc:sqlite:" + dbPath;
            Connection conn = DriverManager.getConnection(url);

            // Enable foreign key constraints and optimizations (matching JavaFX setup)
            try (var stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
                stmt.execute("PRAGMA journal_mode = WAL");
                stmt.execute("PRAGMA synchronous = NORMAL");
                stmt.execute("PRAGMA cache_size = 10000");
                stmt.execute("PRAGMA temp_store = MEMORY");
            }

            log.info("Successfully connected to JavaFX database: {}", dbPath);
            return conn;

        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found", e);
        }
    }

    /**
     * Create a connection using the default database path
     */
    public Connection connect() throws SQLException {
        return connect(DEFAULT_JAVAFX_DB_PATH);
    }

    /**
     * Test the database connection
     */
    public boolean testConnection(String dbPath) {
        try (Connection conn = connect(dbPath)) {
            try (var stmt = conn.createStatement()) {
                var rs = stmt.executeQuery("SELECT 1");
                rs.close();
                log.info("JavaFX database connection test successful");
                return true;
            }
        } catch (SQLException e) {
            log.error("JavaFX database connection test failed: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Test the database connection using default path
     */
    public boolean testConnection() {
        return testConnection(DEFAULT_JAVAFX_DB_PATH);
    }

    /**
     * Get database file size in bytes
     */
    public long getDatabaseSize(String dbPath) {
        if (dbPath == null || dbPath.trim().isEmpty()) {
            dbPath = DEFAULT_JAVAFX_DB_PATH;
        }
        File dbFile = new File(dbPath);
        if (dbFile.exists()) {
            return dbFile.length();
        }
        return 0;
    }

    /**
     * Check if the database has the expected todos table
     */
    public boolean hasTodosTable(String dbPath) {
        try (Connection conn = connect(dbPath)) {
            try (var stmt = conn.createStatement()) {
                var rs = stmt.executeQuery(
                    "SELECT name FROM sqlite_master WHERE type='table' AND name='todos'"
                );
                boolean exists = rs.next();
                rs.close();
                log.info("JavaFX database todos table: {}", exists ? "EXISTS" : "NOT FOUND");
                return exists;
            }
        } catch (SQLException e) {
            log.error("Error checking for todos table: {}", e.getMessage(), e);
            return false;
        }
    }
}
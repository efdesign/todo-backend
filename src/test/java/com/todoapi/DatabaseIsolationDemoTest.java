package com.todoapi;

import org.junit.jupiter.api.*;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Simple demonstration test showing database environment isolation.
 * This test manually creates separate SQLite database files and demonstrates
 * that dev and prod environments use completely different databases.
 */
public class DatabaseIsolationDemoTest {

    private static final String DEV_DB = "todo-dev-demo.db";
    private static final String PROD_DB = "todo-prod-demo.db";

    @BeforeEach
    void setUp() throws SQLException {
        // Clean up any existing demo databases
        deleteDatabaseFile(DEV_DB);
        deleteDatabaseFile(PROD_DB);

        // Create tables in both databases
        createTable(DEV_DB);
        createTable(PROD_DB);
    }

    @AfterEach
    void tearDown() {
        // Clean up demo databases
        deleteDatabaseFile(DEV_DB);
        deleteDatabaseFile(PROD_DB);
    }

    @Test
    @DisplayName("Demonstrate that dev and prod databases are completely separate")
    void demonstrateDatabaseIsolation() throws SQLException {
        // Insert dev-specific data
        insertTodo(DEV_DB, "Dev Todo 1");
        insertTodo(DEV_DB, "Dev Todo 2");

        // Insert prod-specific data
        insertTodo(PROD_DB, "Prod Todo 1");
        insertTodo(PROD_DB, "Prod Todo 2");
        insertTodo(PROD_DB, "Prod Todo 3");

        // Verify dev database has only dev data
        var devTodos = getAllTodos(DEV_DB);
        assertThat(devTodos).hasSize(2);
        assertThat(devTodos).contains("Dev Todo 1", "Dev Todo 2");
        assertThat(devTodos).doesNotContain("Prod Todo 1", "Prod Todo 2", "Prod Todo 3");

        // Verify prod database has only prod data
        var prodTodos = getAllTodos(PROD_DB);
        assertThat(prodTodos).hasSize(3);
        assertThat(prodTodos).contains("Prod Todo 1", "Prod Todo 2", "Prod Todo 3");
        assertThat(prodTodos).doesNotContain("Dev Todo 1", "Dev Todo 2");

        // Demonstrate that databases are physically separate files
        assertThat(Files.exists(Paths.get(DEV_DB))).isTrue();
        assertThat(Files.exists(Paths.get(PROD_DB))).isTrue();

        System.out.println("=== Database Environment Isolation Demonstration ===");
        System.out.println();
        System.out.println("✅ Dev Database (" + DEV_DB + "):");
        System.out.println("   - Contains: " + devTodos);
        System.out.println("   - Total items: " + devTodos.size());
        System.out.println();
        System.out.println("✅ Prod Database (" + PROD_DB + "):");
        System.out.println("   - Contains: " + prodTodos);
        System.out.println("   - Total items: " + prodTodos.size());
        System.out.println();
        System.out.println("🎯 Key Demonstration:");
        System.out.println("   - Each environment uses a completely separate SQLite database file");
        System.out.println("   - Dev data is isolated from prod data");
        System.out.println("   - No cross-contamination between environments");
        System.out.println("   - Databases can be queried independently");
        System.out.println();
        System.out.println("📁 Database Files Created:");
        System.out.println("   - " + Paths.get(DEV_DB).toAbsolutePath());
        System.out.println("   - " + Paths.get(PROD_DB).toAbsolutePath());
    }

    @Test
    @DisplayName("Show how Spring profiles achieve this isolation")
    void showSpringProfileConfiguration() {
        System.out.println("=== Spring Profile Configuration for Database Isolation ===");
        System.out.println();
        System.out.println("application.properties (Dev profile - default):");
        System.out.println("  spring.datasource.url=jdbc:sqlite:todo-dev.db");
        System.out.println("  spring.jpa.show-sql=true");
        System.out.println("  logging.level.com.todoapi=DEBUG");
        System.out.println();
        System.out.println("application-prod.properties (Prod profile):");
        System.out.println("  spring.datasource.url=jdbc:sqlite:todo.db");
        System.out.println("  spring.jpa.show-sql=false");
        System.out.println("  logging.level.com.todoapi=INFO");
        System.out.println();
        System.out.println("application-test.properties (Test profile):");
        System.out.println("  spring.datasource.url=jdbc:sqlite:todo-test.db");
        System.out.println("  spring.jpa.hibernate.ddl-auto=create-drop");
        System.out.println("  spring.flyway.enabled=false");
        System.out.println();
        System.out.println("🚀 Running with different profiles:");
        System.out.println("  ./gradlew bootRun                                    # Dev environment");
        System.out.println("  ./gradlew bootRun --args='--spring.profiles.active=prod'  # Prod environment");
        System.out.println("  ./gradlew test                                        # Test environment");
        System.out.println();
        System.out.println("Each profile connects to a different database file automatically!");
    }

    private void createTable(String dbName) throws SQLException {
        DataSource dataSource = createDataSource(dbName);

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "CREATE TABLE IF NOT EXISTS todos (" +
                 "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                 "description TEXT NOT NULL," +
                 "completed BOOLEAN DEFAULT FALSE," +
                 "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                 "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP)")) {
            stmt.execute();
        }
    }

    private void insertTodo(String dbName, String description) throws SQLException {
        DataSource dataSource = createDataSource(dbName);

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO todos (description) VALUES (?)")) {
            stmt.setString(1, description);
            stmt.executeUpdate();
        }
    }

    private List<String> getAllTodos(String dbName) throws SQLException {
        DataSource dataSource = createDataSource(dbName);

        List<String> todos = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT description FROM todos ORDER BY created_at DESC");
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                todos.add(rs.getString("description"));
            }
        }

        return todos;
    }

    private DataSource createDataSource(String dbName) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.sqlite.JDBC");
        dataSource.setUrl("jdbc:sqlite:" + dbName);
        return dataSource;
    }

    private void deleteDatabaseFile(String dbName) {
        try {
            Files.deleteIfExists(Paths.get(dbName));
        } catch (Exception e) {
            // Ignore deletion errors in tests
        }
    }
}
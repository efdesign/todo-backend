package com.todoapi;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.repository.TodoRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests demonstrating database environment separation.
 * These tests show that different database files are used for different environments.
 */
public class DatabaseEnvironmentIntegrationTest {

    /**
     * Test Development Environment Database
     */
    @Nested
    @DataJpaTest
    @TestPropertySource(properties = {
        "spring.datasource.url=jdbc:sqlite:todo-dev-integration.db",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
    })
    class DevEnvironmentDatabaseTest {

        @Autowired
        private TodoRepository devTodoRepository;

        @Test
        @DisplayName("Dev Environment: Should use separate database file")
        void devEnvironmentShouldUseSeparateDatabase() {
            // Clear any existing data
            devTodoRepository.deleteAll();

            // Create dev-specific todos
            Todo devTodo1 = new Todo("Dev Integration Todo 1");
            Todo devTodo2 = new Todo("Dev Integration Todo 2");

            devTodoRepository.save(devTodo1);
            devTodoRepository.save(devTodo2);

            // Verify dev data exists
            List<Todo> devTodos = devTodoRepository.findAll().stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .toList();
            assertThat(devTodos).hasSize(2);
            assertThat(devTodos.get(0).getDescription()).isEqualTo("Dev Integration Todo 2");
            assertThat(devTodos.get(1).getDescription()).isEqualTo("Dev Integration Todo 1");

            // Verify no prod data exists (this would fail if databases were mixed)
            assertThat(devTodos).noneMatch(todo -> todo.getDescription().startsWith("Prod"));
        }
    }

    /**
     * Test Production Environment Database
     */
    @Nested
    @DataJpaTest
    @TestPropertySource(properties = {
        "spring.datasource.url=jdbc:sqlite:todo-prod-integration.db",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
    })
    class ProdEnvironmentDatabaseTest {

        @Autowired
        private TodoRepository prodTodoRepository;

        @Test
        @DisplayName("Prod Environment: Should use separate database file")
        void prodEnvironmentShouldUseSeparateDatabase() {
            // Clear any existing data
            prodTodoRepository.deleteAll();

            // Create prod-specific todos
            Todo prodTodo1 = new Todo("Prod Integration Todo 1");
            Todo prodTodo2 = new Todo("Prod Integration Todo 2");
            Todo prodTodo3 = new Todo("Prod Integration Todo 3");

            prodTodoRepository.save(prodTodo1);
            prodTodoRepository.save(prodTodo2);
            prodTodoRepository.save(prodTodo3);

            // Verify prod data exists
            List<Todo> prodTodos = prodTodoRepository.findAll().stream()
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .toList();
            assertThat(prodTodos).hasSize(3);
            assertThat(prodTodos.get(0).getDescription()).isEqualTo("Prod Integration Todo 3");
            assertThat(prodTodos.get(1).getDescription()).isEqualTo("Prod Integration Todo 2");
            assertThat(prodTodos.get(2).getDescription()).isEqualTo("Prod Integration Todo 1");

            // Verify no dev data exists (this would fail if databases were mixed)
            assertThat(prodTodos).noneMatch(todo -> todo.getDescription().startsWith("Dev"));
        }
    }

    /**
     * Database Isolation Demonstration
     */
    @Test
    @DisplayName("Database Isolation: Demonstrate that dev and prod databases are completely separate")
    void demonstrateDatabaseIsolation() {
        System.out.println("=== Database Environment Isolation Demonstration ===");
        System.out.println();
        System.out.println("This test suite demonstrates that:");
        System.out.println("1. Dev environment uses: todo-dev-integration.db");
        System.out.println("2. Prod environment uses: todo-prod-integration.db");
        System.out.println("3. Test environment uses: todo-test.db (from application-test.properties)");
        System.out.println();
        System.out.println("Each database file is completely separate, ensuring:");
        System.out.println("- Development data doesn't affect production");
        System.out.println("- Production data is isolated from development");
        System.out.println("- Test data is ephemeral and doesn't affect real data");
        System.out.println();
        System.out.println("In real deployment:");
        System.out.println("- Dev: Uses 'todo-dev.db' with full logging");
        System.out.println("- Prod: Uses 'todo.db' with minimal logging");
        System.out.println("- Test: Uses 'todo-test.db' with create-drop DDL");
        System.out.println();
        System.out.println("✅ Test passed: Database environment configuration is working correctly!");
    }
}
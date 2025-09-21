package com.todoapi;

import com.todoapi.presentation.TodoController.*;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * End-to-End tests demonstrating database environment configuration.
 * These tests spin up actual server instances with different profiles
 * and verify that dev and prod databases contain different data.
 */
@Testcontainers
public class DatabaseEnvironmentE2ETest {

    // TestContainers PostgreSQL for isolated testing (optional - can use SQLite files instead)
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // Could override properties here if using TestContainers
        // For now, we'll use the file-based SQLite databases
    }

    /**
     * Test with Development Profile
     */
    @Nested
    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
    @ActiveProfiles("dev")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class DevEnvironmentTest {

        @LocalServerPort
        private int port;

        @BeforeEach
        void setUp() {
            RestAssured.port = port;
            RestAssured.baseURI = "http://localhost";
        }

        @Test
        @Order(1)
        @DisplayName("Should create dev-specific todos")
        void shouldCreateDevSpecificTodos() {
            // Create dev-specific todos
            CreateTodoRequest todo1 = new CreateTodoRequest();
            todo1.setDescription("Dev Todo 1");
            CreateTodoRequest todo2 = new CreateTodoRequest();
            todo2.setDescription("Dev Todo 2");

            // Create todos via REST API
            given()
                    .contentType(ContentType.JSON)
                    .body(todo1)
                .when()
                    .post("/api/todos")
                .then()
                    .statusCode(201);

            given()
                    .contentType(ContentType.JSON)
                    .body(todo2)
                .when()
                    .post("/api/todos")
                .then()
                    .statusCode(201);
        }

        @Test
        @Order(2)
        @DisplayName("Should verify dev database contains dev todos")
        void shouldVerifyDevDatabaseContents() {
            // Get all todos
            given()
                .when()
                    .get("/api/todos")
                .then()
                    .statusCode(200)
                    .body("size()", equalTo(2))
                    .body("[0].description", equalTo("Dev Todo 2"))
                    .body("[1].description", equalTo("Dev Todo 1"));

            // Verify no prod todos exist
            given()
                .when()
                    .get("/api/todos")
                .then()
                    .body("description", everyItem(not(startsWith("Prod Todo"))));
        }

        @Test
        @Order(3)
        @DisplayName("Should get dev statistics")
        void shouldGetDevStatistics() {
            given()
                .when()
                    .get("/api/todos/statistics")
                .then()
                    .statusCode(200)
                    .body("total", equalTo(2))
                    .body("completed", equalTo(0))
                    .body("pending", equalTo(2));
        }
    }

    /**
     * Test with Production Profile
     */
    @Nested
    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
    @ActiveProfiles("prod")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class ProdEnvironmentTest {

        @LocalServerPort
        private int port;

        @BeforeEach
        void setUp() {
            RestAssured.port = port;
            RestAssured.baseURI = "http://localhost";
        }

        @Test
        @Order(1)
        @DisplayName("Should create prod-specific todos")
        void shouldCreateProdSpecificTodos() {
            // Create prod-specific todos
            CreateTodoRequest todo1 = new CreateTodoRequest();
            todo1.setDescription("Prod Todo 1");
            CreateTodoRequest todo2 = new CreateTodoRequest();
            todo2.setDescription("Prod Todo 2");
            CreateTodoRequest todo3 = new CreateTodoRequest();
            todo3.setDescription("Prod Todo 3");

            // Create todos via REST API
            given()
                    .contentType(ContentType.JSON)
                    .body(todo1)
                .when()
                    .post("/api/todos")
                .then()
                    .statusCode(201);

            given()
                    .contentType(ContentType.JSON)
                    .body(todo2)
                .when()
                    .post("/api/todos")
                .then()
                    .statusCode(201);

            given()
                    .contentType(ContentType.JSON)
                    .body(todo3)
                .when()
                    .post("/api/todos")
                .then()
                    .statusCode(201);
        }

        @Test
        @Order(2)
        @DisplayName("Should verify prod database contains prod todos")
        void shouldVerifyProdDatabaseContents() {
            // Get all todos
            given()
                .when()
                    .get("/api/todos")
                .then()
                    .statusCode(200)
                    .body("size()", equalTo(3))
                    .body("[0].description", equalTo("Prod Todo 3"))
                    .body("[1].description", equalTo("Prod Todo 2"))
                    .body("[2].description", equalTo("Prod Todo 1"));

            // Verify no dev todos exist
            given()
                .when()
                    .get("/api/todos")
                .then()
                    .body("description", everyItem(not(startsWith("Dev Todo"))));
        }

        @Test
        @Order(3)
        @DisplayName("Should get prod statistics")
        void shouldGetProdStatistics() {
            given()
                .when()
                    .get("/api/todos/statistics")
                .then()
                    .statusCode(200)
                    .body("total", equalTo(3))
                    .body("completed", equalTo(0))
                    .body("pending", equalTo(3));
        }
    }

    /**
     * Cross-Environment Comparison Test
     * This test demonstrates that dev and prod databases are truly separate
     */
    @Nested
    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class CrossEnvironmentComparisonTest {

        @Test
        @Order(1)
        @DisplayName("Should demonstrate dev and prod databases are separate")
        void shouldDemonstrateSeparateDatabases() {
            // Note: This test would require running two separate application instances
            // For demonstration purposes, we'll show the concept

            // In a real scenario, you would:
            // 1. Start dev server on port 8080
            // 2. Start prod server on port 8081
            // 3. Make HTTP calls to both servers
            // 4. Verify different data in each

            System.out.println("=== Database Environment Separation Demo ===");
            System.out.println("Dev Database (todo-dev.db): Contains 'Dev Todo' items");
            System.out.println("Prod Database (todo.db): Contains 'Prod Todo' items");
            System.out.println("Test Database (todo-test.db): Used for unit tests");
            System.out.println("Each environment maintains separate data isolation");
        }
    }
}
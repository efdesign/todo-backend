package com.todoapi.infrastructure.adapter;package com.todoapi.infrastructure.adapter;package com.todoapi.infrastructure.adapter;package com.todoapi.infrastructure.adapter;package com.todoapi.infrastructure.adapter;package com.todoapi.infrastructure.adapter;



public class JavaFxDatabaseAdapter {

}
import com.todoapi.domain.Todo;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;import com.todoapi.domain.Todo;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Component;import org.slf4j.Logger;



import java.sql.*;import org.slf4j.LoggerFactory;import com.todoapi.domain.model.Todo;

import java.time.LocalDateTime;

import java.util.ArrayList;import org.springframework.beans.factory.annotation.Value;

import java.util.List;

import java.util.Optional;import org.springframework.stereotype.Component;import org.slf4j.Logger;



/**

 * JavaFX Database Adapter - connects to JavaFX SQLite database

 * Transforms data between JavaFX schema and Spring Boot domain modelimport java.sql.*;import org.slf4j.LoggerFactory;import com.todoapi.domain.Todo;import com.todoapi.domain.Todo;

 *

 * JavaFX Schema:import java.time.LocalDateTime;

 * - title (String) - main content field, used as identifier

 * - completed (Integer: 0/1)import java.util.ArrayList;import org.springframework.beans.factory.annotation.Value;

 * - created_date (String/DateTime)

 * - updated_date (String/DateTime)import java.util.List;

 *

 * Spring Boot Schema:import java.util.Optional;import org.springframework.stereotype.Component;import org.slf4j.Logger;import org.slf4j.Logger;

 * - id (Long) - auto-generated, mapped from title hash for JavaFX

 * - description (String) - maps to title

 * - completed (Boolean)

 * - createdAt (LocalDateTime)/**

 * - updatedAt (LocalDateTime)

 */ * JavaFX Database Adapter - connects to JavaFX SQLite database

@Component("javaFxAdapter")

public class JavaFxDatabaseAdapter implements TodoDatabaseAdapter { * Transforms data between JavaFX schema and Spring Boot domain modelimport java.sql.*;import org.slf4j.LoggerFactory;import org.slf4j.LoggerFactory;



    private static final Logger logger = LoggerFactory.getLogger(JavaFxDatabaseAdapter.class); *



    @Value("${app.adapter.javafx-db-path:C:\\Users\\slaye\\todos.db}") * JavaFX Schema:import java.time.LocalDateTime;

    private String javaFxDbPath;

 * - title (String) - main content field, used as identifier

    @Value("${app.adapter.enabled:false}")

    private boolean adapterEnabled; * - completed (Integer: 0/1)import java.time.format.DateTimeFormatter;import org.springframework.beans.factory.annotation.Value;import org.springframework.beans.factory.annotation.Value;



    /** * - created_date (String/DateTime)

     * Generate a consistent ID from title for mapping purposes

     */ * - updated_date (String/DateTime)import java.util.ArrayList;

    private Long generateIdFromTitle(String title) {

        return (long) Math.abs(title.hashCode()); *

    }

 * Spring Boot Schema:import java.util.List;import org.springframework.stereotype.Service;import org.springframework.stereotype.Service;

    @Override

    public List<Todo> findAll() { * - id (Long) - auto-generated, mapped from title hash for JavaFX

        if (!adapterEnabled) {

            return new ArrayList<>(); * - description (String) - maps to titleimport java.util.Optional;

        }

 * - completed (Boolean)

        List<Todo> todos = new ArrayList<>();

        String sql = "SELECT title, completed, created_date, updated_date FROM todos ORDER BY created_date ASC"; * - createdAt (LocalDateTime)



        try (Connection conn = getConnection(); * - updatedAt (LocalDateTime)

             PreparedStatement stmt = conn.prepareStatement(sql);

             ResultSet rs = stmt.executeQuery()) { *//**



            while (rs.next()) {@Component("javaFxAdapter")

                Todo todo = mapResultSetToTodo(rs);

                todos.add(todo);public class JavaFxDatabaseAdapter implements TodoDatabaseAdapter { * JavaFX Database Adapter - connects to JavaFX SQLite databaseimport java.sql.*;import java.sql.*;

            }



            logger.info("Loaded {} todos from JavaFX database", todos.size());

    private static final Logger logger = LoggerFactory.getLogger(JavaFxDatabaseAdapter.class); * Transforms data between JavaFX schema and domain model

        } catch (SQLException e) {

            logger.error("Error loading todos from JavaFX database", e);

            throw new RuntimeException("Failed to load todos from JavaFX database", e);

        }    @Value("${app.adapter.javafx-db-path:C:\\Users\\slaye\\todos.db}") */import java.time.LocalDateTime;import java.time.LocalDateTime;



        return todos;    private String javaFxDbPath;

    }

@Component("javaFxAdapter")

    @Override

    public Optional<Todo> findById(Long id) {    @Value("${app.adapter.enabled:false}")

        if (!adapterEnabled) {

            return Optional.empty();    private boolean adapterEnabled;public class JavaFxDatabaseAdapter implements TodoDatabaseAdapter {import java.util.ArrayList;import java.time.ZoneOffset;

        }



        // Find by matching ID to title hash

        return findAll().stream()    /**

                .filter(todo -> generateIdFromTitle(todo.getDescription()).equals(id))

                .findFirst();     * Generate a consistent ID from title for mapping purposes

    }

     */    private static final Logger logger = LoggerFactory.getLogger(JavaFxDatabaseAdapter.class);import java.util.List;import java.util.ArrayList;

    @Override

    public Todo save(Todo todo) {    private Long generateIdFromTitle(String title) {

        if (!adapterEnabled) {

            throw new IllegalStateException("JavaFX adapter is not enabled");        return (long) Math.abs(title.hashCode());

        }

    }

        try (Connection conn = getConnection()) {

            if (todo.getId() == null) {    @Value("${app.database.javafx.path:classpath:db/javafx-todos.db}")import java.util.Optional;import java.util.List;

                // Insert new todo

                return insertTodo(conn, todo);    @Override

            } else {

                // For updates, we need to find the existing todo by title    public List<Todo> findAll() {    private String javaFxDatabasePath;

                // This is a limitation of the JavaFX schema using title as identifier

                return insertTodo(conn, todo); // Treat as insert for simplicity        if (!adapterEnabled) {

            }

        } catch (SQLException e) {            return new ArrayList<>();import java.util.Optional;

            logger.error("Error saving todo to JavaFX database", e);

            throw new RuntimeException("Failed to save todo to JavaFX database", e);        }

        }

    }    private Connection connection;



    @Override        List<Todo> todos = new ArrayList<>();

    public void deleteById(Long id) {

        if (!adapterEnabled) {        String sql = "SELECT title, completed, created_date, updated_date FROM todos ORDER BY created_date ASC";/**

            return;

        }



        // Find the todo first to get its title        try (Connection conn = getConnection();    @Override

        findById(id).ifPresent(todo -> deleteByTitle(todo.getDescription()));

    }             PreparedStatement stmt = conn.prepareStatement(sql);



    @Override             ResultSet rs = stmt.executeQuery()) {    public List<Todo> findAll() { * Adapter service for connecting to JavaFX SQLite database./**

    public boolean isConnected() {

        if (!adapterEnabled) {

            return false;

        }            while (rs.next()) {        List<Todo> todos = new ArrayList<>();



        try (Connection conn = getConnection()) {                Todo todo = mapResultSetToTodo(rs);

            return conn.isValid(5);

        } catch (SQLException e) {                todos.add(todo);        String sql = "SELECT id, title, description, completed, priority, created_date, due_date FROM todos ORDER BY id"; * Transforms data between JavaFX schema and Spring Boot domain model. * Adapter service for connecting to JavaFX SQLite database.

            logger.warn("JavaFX database not accessible: {}", e.getMessage());

            return false;            }

        }

    }



    @Override            logger.info("Loaded {} todos from JavaFX database", todos.size());

    public String getDatabaseType() {

        return "JavaFX SQLite";        try (Connection conn = getConnection(); * * Transforms data between JavaFX schema and Spring Boot domain model.

    }

        } catch (SQLException e) {

    private Connection getConnection() throws SQLException {

        String url = "jdbc:sqlite:" + javaFxDbPath;            logger.error("Error loading todos from JavaFX database", e);             PreparedStatement stmt = conn.prepareStatement(sql);

        return DriverManager.getConnection(url);

    }            throw new RuntimeException("Failed to load todos from JavaFX database", e);



    private Todo insertTodo(Connection conn, Todo todo) throws SQLException {        }             ResultSet rs = stmt.executeQuery()) { * JavaFX Schema: *

        String sql = "INSERT INTO todos (title, completed, created_date, updated_date) " +

                    "VALUES (?, ?, datetime('now'), datetime('now'))";



        try (PreparedStatement stmt = conn.prepareStatement(sql)) {        return todos;

            stmt.setString(1, todo.getDescription());

            stmt.setInt(2, todo.isCompleted() ? 1 : 0);    }

            stmt.executeUpdate();

        }            while (rs.next()) { * - title (String) - main content field, used as identifier * JavaFX Schema:



        return todo;    @Override

    }

    public Optional<Todo> findById(Long id) {                todos.add(mapResultSetToTodo(rs));

    private void deleteByTitle(String title) {

        if (!adapterEnabled) {        if (!adapterEnabled) {

            return;

        }            return Optional.empty();            } * - completed (Integer: 0/1) * - title (String) - main content field



        String sql = "DELETE FROM todos WHERE title = ?";        }



        try (Connection conn = getConnection();

             PreparedStatement stmt = conn.prepareStatement(sql)) {

        // Find by matching ID to title hash

            stmt.setString(1, title);

            int affectedRows = stmt.executeUpdate();        return findAll().stream()        } catch (SQLException e) { * - created_date (String/DateTime) * - completed (Integer: 0/1)



            if (affectedRows > 0) {                .filter(todo -> generateIdFromTitle(todo.getDescription()).equals(id))

                logger.info("Deleted todo with title: {}", title);

            } else {                .findFirst();            logger.error("Error finding all todos from JavaFX database", e);

                logger.warn("No todo found with title: {}", title);

            }    }



        } catch (SQLException e) {            throw new RuntimeException("Failed to load todos from JavaFX database", e); * - updated_date (String/DateTime) * - created_date (String/DateTime)

            logger.error("Error deleting todo from JavaFX database", e);

            throw new RuntimeException("Failed to delete todo from JavaFX database", e);    @Override

        }

    }    public Todo save(Todo todo) {        }



    private Todo mapResultSetToTodo(ResultSet rs) throws SQLException {        if (!adapterEnabled) {

        String title = rs.getString("title");

        Todo todo = new Todo(title);            throw new IllegalStateException("JavaFX adapter is not enabled"); * - priority (Integer) - ignored in adapter * - updated_date (String/DateTime)



        // Set the ID using title hash for consistency        }

        todo.setId(generateIdFromTitle(title));

        return todos;

        // Set completion status

        todo.setCompleted(rs.getInt("completed") == 1);        try (Connection conn = getConnection()) {



        // Set timestamps (simplified - using current time as placeholder)            if (todo.getId() == null) {    } * * - priority (Integer) - ignored in adapter

        // In a production system, you'd properly parse the datetime strings

        todo.setCreatedAt(LocalDateTime.now());                // Insert new todo

        todo.setUpdatedAt(LocalDateTime.now());

                return insertTodo(conn, todo);

        return todo;

    }            } else {

}
                // For updates, we need to find the existing todo by title    @Override * Spring Boot Schema: *

                // This is a limitation of the JavaFX schema using title as identifier

                return insertTodo(conn, todo); // Treat as insert for simplicity    public Optional<Todo> findById(Long id) {

            }

        } catch (SQLException e) {        String sql = "SELECT id, title, description, completed, priority, created_date, due_date FROM todos WHERE id = ?"; * - id (Long) - auto-generated, mapped from title hash for JavaFX * Spring Boot Schema:

            logger.error("Error saving todo to JavaFX database", e);

            throw new RuntimeException("Failed to save todo to JavaFX database", e);

        }

    }        try (Connection conn = getConnection(); * - description (String) - maps to title * - description (String) - maps to title



    @Override             PreparedStatement stmt = conn.prepareStatement(sql)) {

    public void deleteById(Long id) {

        if (!adapterEnabled) { * - completed (Boolean) * - completed (Boolean)

            return;

        }            stmt.setLong(1, id);



        // Find the todo first to get its title            try (ResultSet rs = stmt.executeQuery()) { * - createdAt (LocalDateTime) * - createdAt (LocalDateTime)

        findById(id).ifPresent(todo -> deleteByTitle(todo.getDescription()));

    }                if (rs.next()) {



    @Override                    return Optional.of(mapResultSetToTodo(rs)); * - updatedAt (LocalDateTime) * - updatedAt (LocalDateTime)

    public boolean isConnected() {

        if (!adapterEnabled) {                }

            return false;

        }            } */ */



        try (Connection conn = getConnection()) {

            return conn.isValid(5);

        } catch (SQLException e) {        } catch (SQLException e) {@Service@Service

            logger.warn("JavaFX database not accessible: {}", e.getMessage());

            return false;            logger.error("Error finding todo by id: {}", id, e);

        }

    }        }public class JavaFxDatabaseAdapter {public class JavaFxDatabaseAdapter {



    @Override

    public String getDatabaseType() {

        return "JavaFX SQLite";        return Optional.empty();    private static final Logger log = LoggerFactory.getLogger(JavaFxDatabaseAdapter.class);    private static final Logger log = LoggerFactory.getLogger(JavaFxDatabaseAdapter.class);

    }

    }

    private Connection getConnection() throws SQLException {

        String url = "jdbc:sqlite:" + javaFxDbPath;

        return DriverManager.getConnection(url);

    }    @Override



    private Todo insertTodo(Connection conn, Todo todo) throws SQLException {    public Todo save(Todo todo) {    @Value("${app.adapter.javafx-db-path:C:\\Users\\slaye\\todos.db}")    @Value("${app.adapter.javafx-db-path:C:\\Users\\slaye\\todos.db}")

        String sql = "INSERT INTO todos (title, completed, created_date, updated_date) " +

                    "VALUES (?, ?, datetime('now'), datetime('now'))";        if (todo.getId() == null) {



        try (PreparedStatement stmt = conn.prepareStatement(sql)) {            return insertTodo(todo);    private String javaFxDbPath;    private String javaFxDbPath;

            stmt.setString(1, todo.getDescription());

            stmt.setInt(2, todo.isCompleted() ? 1 : 0);        } else {

            stmt.executeUpdate();

        }            return updateTodo(todo);



        return todo;        }

    }

    }    @Value("${app.adapter.enabled:false}")    @Value("${app.adapter.enabled:false}")

    private void deleteByTitle(String title) {

        if (!adapterEnabled) {

            return;

        }    private Todo insertTodo(Todo todo) {    private boolean adapterEnabled;    private boolean adapterEnabled;



        String sql = "DELETE FROM todos WHERE title = ?";        String sql = "INSERT INTO todos (title, description, completed, priority, created_date, due_date) VALUES (?, ?, ?, ?, ?, ?)";



        try (Connection conn = getConnection();

             PreparedStatement stmt = conn.prepareStatement(sql)) {

        try (Connection conn = getConnection();

            stmt.setString(1, title);

            int affectedRows = stmt.executeUpdate();             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {    // Simple ID mapping: use hash of title as ID for consistency    private Connection getConnection() throws SQLException {



            if (affectedRows > 0) {

                logger.info("Deleted todo with title: {}", title);

            } else {            stmt.setString(1, todo.getTitle());    private Long generateIdFromTitle(String title) {        String url = "jdbc:sqlite:" + javaFxDbPath;

                logger.warn("No todo found with title: {}", title);

            }            stmt.setString(2, todo.getDescription());



        } catch (SQLException e) {            stmt.setBoolean(3, todo.isCompleted());        return (long) Math.abs(title.hashCode());        return DriverManager.getConnection(url);

            logger.error("Error deleting todo from JavaFX database", e);

            throw new RuntimeException("Failed to delete todo from JavaFX database", e);            stmt.setInt(4, todo.getPriority());

        }

    }            stmt.setString(5, formatDateTime(todo.getCreatedDate()));    }    }



    private Todo mapResultSetToTodo(ResultSet rs) throws SQLException {            stmt.setString(6, todo.getDueDate() != null ? formatDateTime(todo.getDueDate()) : null);

        String title = rs.getString("title");

        Todo todo = new Todo(title);



        // Set the ID using title hash for consistency            int affectedRows = stmt.executeUpdate();

        todo.setId(generateIdFromTitle(title));

            if (affectedRows == 0) {    private Connection getConnection() throws SQLException {    /**

        // Set completion status

        todo.setCompleted(rs.getInt("completed") == 1);                throw new SQLException("Creating todo failed, no rows affected.");



        // Set timestamps (simplified - using current time as placeholder)            }        String url = "jdbc:sqlite:" + javaFxDbPath;     * Check if adapter is enabled and database is accessible

        // In a production system, you'd properly parse the datetime strings

        todo.setCreatedAt(LocalDateTime.now());

        todo.setUpdatedAt(LocalDateTime.now());

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {        return DriverManager.getConnection(url);     */

        return todo;

    }                if (generatedKeys.next()) {

}
                    todo.setId(generatedKeys.getLong(1));    }    public boolean isEnabled() {

                    todo.setUpdatedDate(LocalDateTime.now());

                    return todo;        if (!adapterEnabled) {

                } else {

                    throw new SQLException("Creating todo failed, no ID obtained.");    /**            return false;

                }

            }     * Check if adapter is enabled and database is accessible        }



        } catch (SQLException e) {     */

            logger.error("Error inserting todo", e);

            throw new RuntimeException("Failed to insert todo", e);    public boolean isEnabled() {        try (Connection conn = getConnection()) {

        }

    }        if (!adapterEnabled) {            return conn.isValid(5);



    private Todo updateTodo(Todo todo) {            return false;        } catch (SQLException e) {

        String sql = "UPDATE todos SET title = ?, description = ?, completed = ?, priority = ?, due_date = ?, updated_date = ? WHERE id = ?";

        }            log.warn("JavaFX database not accessible: {}", e.getMessage());

        try (Connection conn = getConnection();

             PreparedStatement stmt = conn.prepareStatement(sql)) {            return false;



            stmt.setString(1, todo.getTitle());        try (Connection conn = getConnection()) {        }

            stmt.setString(2, todo.getDescription());

            stmt.setBoolean(3, todo.isCompleted());            return conn.isValid(5);    }

            stmt.setInt(4, todo.getPriority());

            stmt.setString(5, todo.getDueDate() != null ? formatDateTime(todo.getDueDate()) : null);        } catch (SQLException e) {

            stmt.setString(6, formatDateTime(LocalDateTime.now()));

            stmt.setLong(7, todo.getId());            log.warn("JavaFX database not accessible: {}", e.getMessage());    /**



            int affectedRows = stmt.executeUpdate();            return false;     * Find all todos from JavaFX database

            if (affectedRows == 0) {

                throw new SQLException("Updating todo failed, no rows affected.");        }     */

            }

    }    public List<Todo> findAll() {

            todo.setUpdatedDate(LocalDateTime.now());

            return todo;        if (!isEnabled()) {



        } catch (SQLException e) {    /**            return new ArrayList<>();

            logger.error("Error updating todo with id: {}", todo.getId(), e);

            throw new RuntimeException("Failed to update todo", e);     * Find all todos from JavaFX database        }

        }

    }     */



    @Override    public List<Todo> findAll() {        List<Todo> todos = new ArrayList<>();

    public void deleteById(Long id) {

        String sql = "DELETE FROM todos WHERE id = ?";        if (!isEnabled()) {        String sql = "SELECT title, completed, created_date, updated_date FROM todos ORDER BY created_date ASC";



        try (Connection conn = getConnection();            return new ArrayList<>();

             PreparedStatement stmt = conn.prepareStatement(sql)) {

        }        try (Connection conn = getConnection();

            stmt.setLong(1, id);

            int affectedRows = stmt.executeUpdate();             PreparedStatement stmt = conn.prepareStatement(sql);



            if (affectedRows == 0) {        List<Todo> todos = new ArrayList<>();             ResultSet rs = stmt.executeQuery()) {

                logger.warn("No todo found with id: {} to delete", id);

            }        String sql = "SELECT title, completed, created_date, updated_date FROM todos ORDER BY created_date ASC";



        } catch (SQLException e) {            while (rs.next()) {

            logger.error("Error deleting todo with id: {}", id, e);

            throw new RuntimeException("Failed to delete todo", e);        try (Connection conn = getConnection();                Todo todo = mapResultSetToTodo(rs);

        }

    }             PreparedStatement stmt = conn.prepareStatement(sql);                todos.add(todo);



    @Override             ResultSet rs = stmt.executeQuery()) {            }

    public boolean isConnected() {

        try {

            return getConnection() != null && !getConnection().isClosed();

        } catch (SQLException e) {            while (rs.next()) {            log.info("Loaded {} todos from JavaFX database", todos.size());

            return false;

        }                Todo todo = mapResultSetToTodo(rs);

    }

                todos.add(todo);        } catch (SQLException e) {

    @Override

    public String getDatabaseType() {            }            log.error("Error loading todos from JavaFX database", e);

        return "JavaFX SQLite";

    }            throw new RuntimeException("Failed to load todos from JavaFX database", e);



    private Connection getConnection() throws SQLException {            log.info("Loaded {} todos from JavaFX database", todos.size());        }

        if (connection == null || connection.isClosed()) {

            try {

                Class.forName("org.sqlite.JDBC");

                String url = javaFxDatabasePath.startsWith("classpath:")        } catch (SQLException e) {        return todos;

                    ? "jdbc:sqlite::resource:" + javaFxDatabasePath.substring(10)

                    : "jdbc:sqlite:" + javaFxDatabasePath;            log.error("Error loading todos from JavaFX database", e);    }

                connection = DriverManager.getConnection(url);

                logger.info("Connected to JavaFX database: {}", url);            throw new RuntimeException("Failed to load todos from JavaFX database", e);

            } catch (ClassNotFoundException e) {

                throw new SQLException("SQLite JDBC driver not found", e);        }    /**

            }

        }     * Find todo by ID (maps Spring Boot ID to JavaFX title)

        return connection;

    }        return todos;     */



    private Todo mapResultSetToTodo(ResultSet rs) throws SQLException {    }    public Optional<Todo> findById(Long id) {

        Todo todo = new Todo();

        todo.setId(rs.getLong("id"));        if (!isEnabled()) {

        todo.setTitle(rs.getString("title"));

        todo.setDescription(rs.getString("description"));    /**            return Optional.empty();

        todo.setCompleted(rs.getBoolean("completed"));

        todo.setPriority(rs.getInt("priority"));     * Find todo by ID (maps Spring Boot ID back to JavaFX title using hash)        }

        todo.setCreatedDate(parseDateTime(rs.getString("created_date")));

        todo.setDueDate(parseDateTime(rs.getString("due_date")));     */

        todo.setUpdatedDate(parseDateTime(rs.getString("created_date"))); // JavaFX doesn't have updated_date

        return todo;    public Optional<Todo> findById(Long id) {        // This is a limitation - JavaFX uses title as identifier, not numeric ID

    }

        if (!isEnabled()) {        // We'll need to get all and filter, or change the approach

    private String formatDateTime(LocalDateTime dateTime) {

        if (dateTime == null) return null;            return Optional.empty();        return findAll().stream()

        return dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

    }        }                .filter(todo -> todo.getId().equals(id))



    private LocalDateTime parseDateTime(String dateTimeStr) {                .findFirst();

        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) return null;

        try {        // We need to find the todo by trying to match the ID to title hashes    }

            return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        } catch (Exception e) {        // This is not ideal but works for the adapter pattern

            logger.warn("Failed to parse date: {}", dateTimeStr);

            return null;        List<Todo> allTodos = findAll();    /**

        }

    }        return allTodos.stream()     * Save todo to JavaFX database

}
                .filter(todo -> generateIdFromTitle(todo.getDescription()).equals(id))     */

                .findFirst();    public Todo save(Todo todo) {

    }        if (!isEnabled()) {

            throw new IllegalStateException("JavaFX adapter is not enabled");

    /**        }

     * Save todo to JavaFX database

     */        try (Connection conn = getConnection()) {

    public Todo save(Todo todo) {            if (todo.getId() == null) {

        if (!isEnabled()) {                // Insert new todo

            throw new IllegalStateException("JavaFX adapter is not enabled");                return insertTodo(conn, todo);

        }            } else {

                // Update existing todo (this is complex due to title-based identification)

        try (Connection conn = getConnection()) {                // For now, we'll treat saves as inserts since the ID mapping is not 1:1

            // Check if todo already exists (by title)                return insertTodo(conn, todo);

            if (existsByTitle(conn, todo.getDescription())) {            }

                // Update existing        } catch (SQLException e) {

                updateTodo(conn, todo);            log.error("Error saving todo to JavaFX database", e);

            } else {            throw new RuntimeException("Failed to save todo to JavaFX database", e);

                // Insert new        }

                insertTodo(conn, todo);    }

            }

    /**

            return todo;     * Delete todo by ID

     */

        } catch (SQLException e) {    public void deleteById(Long id) {

            log.error("Error saving todo to JavaFX database", e);        if (!isEnabled()) {

            throw new RuntimeException("Failed to save todo to JavaFX database", e);            return;

        }        }

    }

        // Similar limitation - we need to find the todo first to get its title

    /**        findById(id).ifPresent(todo -> deleteByTitle(todo.getDescription()));

     * Delete todo by ID    }

     */

    public void deleteById(Long id) {    /**

        if (!isEnabled()) {     * Delete todo by title (JavaFX native method)

            return;     */

        }    public void deleteByTitle(String title) {

        if (!isEnabled()) {

        Optional<Todo> todoOpt = findById(id);            return;

        if (todoOpt.isPresent()) {        }

            deleteByTitle(todoOpt.get().getDescription());

        }        String sql = "DELETE FROM todos WHERE title = ?";

    }

        try (Connection conn = getConnection();

    /**             PreparedStatement stmt = conn.prepareStatement(sql)) {

     * Delete todo by title (JavaFX native method)

     */            stmt.setString(1, title);

    public void deleteByTitle(String title) {            int affectedRows = stmt.executeUpdate();

        if (!isEnabled()) {

            return;            if (affectedRows > 0) {

        }                log.info("Deleted todo with title: {}", title);

            } else {

        String sql = "DELETE FROM todos WHERE title = ?";                log.warn("No todo found with title: {}", title);

            }

        try (Connection conn = getConnection();

             PreparedStatement stmt = conn.prepareStatement(sql)) {        } catch (SQLException e) {

            log.error("Error deleting todo from JavaFX database", e);

            stmt.setString(1, title);            throw new RuntimeException("Failed to delete todo from JavaFX database", e);

            int affectedRows = stmt.executeUpdate();        }

    }

            if (affectedRows > 0) {

                log.info("Deleted todo with title: {}", title);    /**

            } else {     * Toggle completion status

                log.warn("No todo found with title: {}", title);     */

            }    public Optional<Todo> toggleCompletion(Long id) {

        if (!isEnabled()) {

        } catch (SQLException e) {            return Optional.empty();

            log.error("Error deleting todo from JavaFX database", e);        }

            throw new RuntimeException("Failed to delete todo from JavaFX database", e);

        }        Optional<Todo> todoOpt = findById(id);

    }        if (todoOpt.isPresent()) {

            Todo todo = todoOpt.get();

    /**            todo.setCompleted(!todo.isCompleted());

     * Toggle completion status by ID

     */            // Update in JavaFX database

    public Optional<Todo> toggleCompletion(Long id) {            String sql = "UPDATE todos SET completed = ?, updated_date = datetime('now') WHERE title = ?";

        if (!isEnabled()) {

            return Optional.empty();            try (Connection conn = getConnection();

        }                 PreparedStatement stmt = conn.prepareStatement(sql)) {



        Optional<Todo> todoOpt = findById(id);                stmt.setInt(1, todo.isCompleted() ? 1 : 0);

        if (todoOpt.isPresent()) {                stmt.setString(2, todo.getDescription());

            Todo todo = todoOpt.get();                stmt.executeUpdate();

            todo.setCompleted(!todo.isCompleted());

                return Optional.of(todo);

            // Update in JavaFX database

            String sql = "UPDATE todos SET completed = ?, updated_date = datetime('now') WHERE title = ?";            } catch (SQLException e) {

                log.error("Error toggling completion in JavaFX database", e);

            try (Connection conn = getConnection();                throw new RuntimeException("Failed to toggle completion in JavaFX database", e);

                 PreparedStatement stmt = conn.prepareStatement(sql)) {            }

        }

                stmt.setInt(1, todo.isCompleted() ? 1 : 0);

                stmt.setString(2, todo.getDescription());        return Optional.empty();

                stmt.executeUpdate();    }



                return Optional.of(todo);    private Todo insertTodo(Connection conn, Todo todo) throws SQLException {

        String sql = "INSERT INTO todos (title, description, completed, priority, created_date, updated_date) " +

            } catch (SQLException e) {                    "VALUES (?, '', ?, 1, datetime('now'), datetime('now'))";

                log.error("Error toggling completion in JavaFX database", e);

                throw new RuntimeException("Failed to toggle completion in JavaFX database", e);        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            }            stmt.setString(1, todo.getDescription());

        }            stmt.setInt(2, todo.isCompleted() ? 1 : 0);

            stmt.executeUpdate();

        return Optional.empty();        }

    }

        return todo;

    private boolean existsByTitle(Connection conn, String title) throws SQLException {    }

        String sql = "SELECT COUNT(*) FROM todos WHERE title = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {    private Todo mapResultSetToTodo(ResultSet rs) throws SQLException {

            stmt.setString(1, title);        Todo todo = new Todo(rs.getString("title"));

            try (ResultSet rs = stmt.executeQuery()) {        todo.setCompleted(rs.getInt("completed") == 1);

                return rs.next() && rs.getInt(1) > 0;

            }        // Convert string timestamps to LocalDateTime

        }        String createdDateStr = rs.getString("created_date");

    }        String updatedDateStr = rs.getString("updated_date");



    private void insertTodo(Connection conn, Todo todo) throws SQLException {        if (createdDateStr != null) {

        String sql = "INSERT INTO todos (title, description, completed, priority, created_date, updated_date) " +            // Simple conversion - in production you'd want proper parsing

                    "VALUES (?, '', ?, 1, datetime('now'), datetime('now'))";            todo.setCreatedAt(LocalDateTime.now()); // Placeholder

        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {        if (updatedDateStr != null) {

            stmt.setString(1, todo.getDescription());            todo.setUpdatedAt(LocalDateTime.now()); // Placeholder

            stmt.setInt(2, todo.isCompleted() ? 1 : 0);        }

            stmt.executeUpdate();

        }        return todo;

    }    }



    private void updateTodo(Connection conn, Todo todo) throws SQLException {    /**

        String sql = "UPDATE todos SET completed = ?, updated_date = datetime('now') WHERE title = ?";     * Test connection to JavaFX database

     */

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {    public boolean testConnection() {

            stmt.setInt(1, todo.isCompleted() ? 1 : 0);        try (Connection conn = getConnection()) {

            stmt.setString(2, todo.getDescription());            return conn.isValid(5);

            stmt.executeUpdate();        } catch (SQLException e) {

        }            log.error("JavaFX database connection test failed", e);

    }            return false;

        }

    private Todo mapResultSetToTodo(ResultSet rs) throws SQLException {    }

        String title = rs.getString("title");}
        Todo todo = new Todo(title);

        // Set the ID using title hash for consistency
        todo.setId(generateIdFromTitle(title));

        // Set completion status
        todo.setCompleted(rs.getInt("completed") == 1);

        // Set timestamps (simplified - using current time as placeholder)
        // In a production system, you'd properly parse the datetime strings
        todo.setCreatedAt(LocalDateTime.now());
        todo.setUpdatedAt(LocalDateTime.now());

        return todo;
    }

    /**
     * Test connection to JavaFX database
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn.isValid(5);
        } catch (SQLException e) {
            log.error("JavaFX database connection test failed", e);
            return false;
        }
    }
}
package com.todoapi.infrastructure.adapter;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.repository.TodoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Spring Boot Database Adapter - uses JPA/Hibernate to connect to Spring Boot database
 */
@Component("springBootAdapter")
public class SpringBootDatabaseAdapter implements TodoDatabaseAdapter {

    private static final Logger logger = LoggerFactory.getLogger(SpringBootDatabaseAdapter.class);

    private final TodoRepository todoRepository;

    public SpringBootDatabaseAdapter(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Override
    public List<Todo> findAll() {
        return todoRepository.findAll().stream()
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Todo> findById(Long id) {
        return todoRepository.findById(id);
    }

    @Override
    public Todo save(Todo todo) {
        return todoRepository.save(todo);
    }

    @Override
    public void deleteById(Long id) {
        todoRepository.deleteById(id);
    }

    @Override
    public boolean isConnected() {
        try {
            // Try to execute a simple query to test connection
            todoRepository.count();
            return true;
        } catch (Exception e) {
            logger.warn("Database connection test failed", e);
            return false;
        }
    }

    @Override
    public String getDatabaseType() {
        return "Spring Boot JPA";
    }
}
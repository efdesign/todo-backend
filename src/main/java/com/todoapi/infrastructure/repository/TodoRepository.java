package com.todoapi.infrastructure.repository;

import com.todoapi.domain.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Todo entities.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    /**
     * Find all todos ordered by creation date (newest first)
     */
    List<Todo> findAllByOrderByCreatedDateDesc();

    /**
     * Find todos by completion status
     */
    List<Todo> findByCompleted(int completed);

    /**
     * Find todos by completion status ordered by creation date
     */
    List<Todo> findByCompletedOrderByCreatedDateDesc(int completed);

    /**
     * Count todos by completion status
     */
    long countByCompleted(int completed);
}
package com.todoapi.application;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for TodoService.
 */
@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    private TodoService todoService;

    @BeforeEach
    void setUp() {
        todoService = new TodoService(todoRepository);
    }

    @Test
    void createTodo_WithValidDescription_ShouldCreateAndReturnTodo() {
        // Given
        String description = "Test todo";
        Todo savedTodo = new Todo(description);
        savedTodo.setId(1L);
        when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

        // When
        Todo result = todoService.createTodo(description);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getDescription()).isEqualTo(description);
        assertThat(result.isCompleted()).isFalse();
        verify(todoRepository).save(any(Todo.class));
    }

    @Test
    void createTodo_WithNullDescription_ShouldThrowException() {
        // When & Then
        assertThatThrownBy(() -> todoService.createTodo(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Todo description cannot be null or empty");
    }

    @Test
    void createTodo_WithEmptyDescription_ShouldThrowException() {
        // When & Then
        assertThatThrownBy(() -> todoService.createTodo(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Todo description cannot be null or empty");
    }

    @Test
    void createTodo_WithWhitespaceOnlyDescription_ShouldThrowException() {
        // When & Then
        assertThatThrownBy(() -> todoService.createTodo("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Todo description cannot be null or empty");
    }

    @Test
    void createTodo_WithTooLongDescription_ShouldThrowException() {
        // Given
        String longDescription = "a".repeat(501);

        // When & Then
        assertThatThrownBy(() -> todoService.createTodo(longDescription))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Todo description cannot exceed 500 characters");
    }

    @Test
    void getAllTodos_ShouldReturnAllTodosOrderedByCreationDate() {
        // Given
        Todo todo1 = createTestTodo(1L, "First todo", LocalDateTime.now().minusHours(2));
        Todo todo2 = createTestTodo(2L, "Second todo", LocalDateTime.now().minusHours(1));
        List<Todo> todos = Arrays.asList(todo1, todo2); // Repository returns unsorted
        when(todoRepository.findAll()).thenReturn(todos);

        // When
        List<Todo> result = todoService.getAllTodos();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(2L); // Newer todo first
        assertThat(result.get(1).getId()).isEqualTo(1L); // Older todo second
    }

    @Test
    void getTodoById_WithExistingId_ShouldReturnTodo() {
        // Given
        Long id = 1L;
        Todo todo = createTestTodo(id, "Test todo");
        when(todoRepository.findById(id)).thenReturn(Optional.of(todo));

        // When
        Optional<Todo> result = todoService.getTodoById(id);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(id);
    }

    @Test
    void getTodoById_WithNonExistingId_ShouldReturnEmpty() {
        // Given
        Long id = 999L;
        when(todoRepository.findById(id)).thenReturn(Optional.empty());

        // When
        Optional<Todo> result = todoService.getTodoById(id);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void updateTodoDescription_WithValidData_ShouldUpdateAndReturnTodo() {
        // Given
        Long id = 1L;
        String newDescription = "Updated description";
        Todo existingTodo = createTestTodo(id, "Original description");
        Todo updatedTodo = createTestTodo(id, newDescription);
        when(todoRepository.findById(id)).thenReturn(Optional.of(existingTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(updatedTodo);

        // When
        Todo result = todoService.updateTodoDescription(id, newDescription);

        // Then
        assertThat(result.getDescription()).isEqualTo(newDescription);
        verify(todoRepository).save(existingTodo);
    }

    @Test
    void updateTodoDescription_WithNonExistingId_ShouldThrowException() {
        // Given
        Long id = 999L;
        when(todoRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> todoService.updateTodoDescription(id, "New description"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Todo not found with id: " + id);
    }

    @Test
    void markTodoAsCompleted_WithExistingId_ShouldMarkAsCompleted() {
        // Given
        Long id = 1L;
        Todo todo = createTestTodo(id, "Test todo");
        todo.setCompleted(false);
        when(todoRepository.findById(id)).thenReturn(Optional.of(todo));
        when(todoRepository.save(any(Todo.class))).thenReturn(todo);

        // When
        Todo result = todoService.markTodoAsCompleted(id);

        // Then
        assertThat(result.isCompleted()).isTrue();
        verify(todoRepository).save(todo);
    }

    @Test
    void deleteTodo_WithExistingId_ShouldDeleteTodo() {
        // Given
        Long id = 1L;
        when(todoRepository.existsById(id)).thenReturn(true);

        // When
        todoService.deleteTodo(id);

        // Then
        verify(todoRepository).deleteById(id);
    }

    @Test
    void deleteTodo_WithNonExistingId_ShouldThrowException() {
        // Given
        Long id = 999L;
        when(todoRepository.existsById(id)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> todoService.deleteTodo(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Todo not found with id: " + id);
    }

    @Test
    void getStatistics_ShouldReturnCorrectStatistics() {
        // Given
        when(todoRepository.count()).thenReturn(10L);
        when(todoRepository.countByCompleted(true)).thenReturn(7L);

        // When
        TodoService.TodoStatistics stats = todoService.getStatistics();

        // Then
        assertThat(stats.getTotal()).isEqualTo(10L);
        assertThat(stats.getCompleted()).isEqualTo(7L);
        assertThat(stats.getPending()).isEqualTo(3L);
    }

    private Todo createTestTodo(Long id, String description) {
        return createTestTodo(id, description, LocalDateTime.now());
    }

    private Todo createTestTodo(Long id, String description, LocalDateTime createdAt) {
        Todo todo = new Todo(description);
        todo.setId(id);
        todo.setCreatedAt(createdAt);
        todo.setUpdatedAt(createdAt);
        return todo;
    }
}
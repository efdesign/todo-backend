package com.todoapi.infrastructure.migration.transformer;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.migration.connector.JavaFxTodoDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for TodoDataTransformer
 */
@SpringBootTest
class TodoDataTransformerTest {

    @Autowired
    private TodoDataTransformer transformer;

    @Test
    void shouldTransformBasicTodo() {
        // Given
        JavaFxTodoDto javaFxTodo = new JavaFxTodoDto(
                1L, "Test Todo", "", 0, 1,
                Instant.now(), Instant.now()
        );

        // When
        Todo result = transformer.transform(javaFxTodo);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getDescription()).isEqualTo("Test Todo");
        assertThat(result.isCompleted()).isFalse();
    }

    @Test
    void shouldTransformCompletedTodo() {
        // Given
        JavaFxTodoDto javaFxTodo = new JavaFxTodoDto(
                1L, "Completed Todo", "", 1, 1,
                Instant.now(), Instant.now()
        );

        // When
        Todo result = transformer.transform(javaFxTodo);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getDescription()).isEqualTo("Completed Todo");
        assertThat(result.isCompleted()).isTrue();
    }

    @Test
    void shouldCombineTitleAndDescription() {
        // Given
        JavaFxTodoDto javaFxTodo = new JavaFxTodoDto(
                1L, "Meeting", "Discuss project status", 0, 1,
                Instant.now(), Instant.now()
        );

        // When
        Todo result = transformer.transform(javaFxTodo);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getDescription()).isEqualTo("Meeting - Discuss project status");
    }

    @Test
    void shouldUseOnlyDescriptionWhenTitleIsEmpty() {
        // Given
        JavaFxTodoDto javaFxTodo = new JavaFxTodoDto(
                1L, "", "Just a description", 0, 1,
                Instant.now(), Instant.now()
        );

        // When
        Todo result = transformer.transform(javaFxTodo);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getDescription()).isEqualTo("Just a description");
    }

    @Test
    void shouldHandleNullInput() {
        // When
        Todo result = transformer.transform(null);

        // Then
        assertThat(result).isNull();
    }

    @Test
    void shouldValidateSuccessfulTransformation() {
        // Given
        JavaFxTodoDto javaFxTodo = new JavaFxTodoDto(
                1L, "Test Todo", "", 0, 1,
                Instant.now(), Instant.now()
        );
        Todo transformed = transformer.transform(javaFxTodo);

        // When
        boolean valid = transformer.validateTransformation(javaFxTodo, transformed);

        // Then
        assertThat(valid).isTrue();
    }

    @Test
    void shouldDetectInvalidTransformation() {
        // Given
        JavaFxTodoDto javaFxTodo = new JavaFxTodoDto(
                1L, "Test Todo", "", 0, 1,
                Instant.now(), Instant.now()
        );
        Todo invalidTodo = new Todo("Wrong Description", false); // Different description

        // When
        boolean valid = transformer.validateTransformation(javaFxTodo, invalidTodo);

        // Then
        assertThat(valid).isFalse();
    }
}
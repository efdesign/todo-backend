package com.todoapi.infrastructure.migration.transformer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for SchemaAnalyzer
 */
@SpringBootTest
class SchemaAnalyzerTest {

    @Autowired
    private SchemaAnalyzer analyzer;

    @Test
    void shouldIdentifyMappableFields() {
        // Test that title field can be mapped
        Optional<String> springBootField = analyzer.getSpringBootField("title");
        assertThat(springBootField).isPresent();
        assertThat(springBootField.get()).isEqualTo("description");

        // Test that completed field can be mapped
        springBootField = analyzer.getSpringBootField("completed");
        assertThat(springBootField).isPresent();
        assertThat(springBootField.get()).isEqualTo("completed");
    }

    @Test
    void shouldIdentifyUnmappableFields() {
        Set<String> unmappable = analyzer.getUnmappableFields();

        assertThat(unmappable).isNotEmpty();
        assertThat(unmappable).contains("priority");
        assertThat(unmappable).doesNotContain("title");
        assertThat(unmappable).doesNotContain("completed");
    }

    @Test
    void shouldValidateMappings() {
        boolean valid = analyzer.validateMappings();
        assertThat(valid).isTrue();
    }

    @Test
    void shouldProvideMigrationWarnings() {
        List<String> warnings = analyzer.getMigrationWarnings();

        assertThat(warnings).isNotEmpty();
        assertThat(warnings).anyMatch(w -> w.contains("title"));
        assertThat(warnings).anyMatch(w -> w.contains("description"));
        assertThat(warnings).anyMatch(w -> w.contains("INTEGER"));
        assertThat(warnings).anyMatch(w -> w.contains("BOOLEAN"));
    }

    @Test
    void shouldGenerateSchemaSummary() {
        String summary = analyzer.getSchemaDifferencesSummary();

        assertThat(summary).isNotEmpty();
        assertThat(summary).contains("JavaFX Schema");
        assertThat(summary).contains("Spring Boot Schema");
        assertThat(summary).contains("Field Mappings");
        assertThat(summary).contains("Data Type Conversions");
    }
}
package com.todoapi.infrastructure.migration.transformer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Utility for analyzing and documenting schema differences between JavaFX and Spring Boot databases.
 * Provides mapping information and validation rules for data migration.
 */
@Component
public class SchemaAnalyzer {
    private static final Logger log = LoggerFactory.getLogger(SchemaAnalyzer.class);

    // JavaFX schema definition (from V1__Initial_schema.sql)
    public static final Map<String, String> JAVAFX_SCHEMA = Map.of(
        "id", "INTEGER PRIMARY KEY AUTOINCREMENT",
        "title", "TEXT NOT NULL",
        "description", "TEXT",
        "completed", "INTEGER NOT NULL DEFAULT 0", // 0=false, 1=true
        "priority", "INTEGER DEFAULT 1",
        "created_date", "DATETIME DEFAULT CURRENT_TIMESTAMP",
        "updated_date", "DATETIME DEFAULT CURRENT_TIMESTAMP"
    );

    // Spring Boot schema definition (from V1__Create_todos_table.sql)
    public static final Map<String, String> SPRING_BOOT_SCHEMA = Map.of(
        "id", "BIGINT AUTO_INCREMENT PRIMARY KEY",
        "description", "VARCHAR(500) NOT NULL",
        "completed", "BOOLEAN NOT NULL",
        "created_at", "DATETIME NOT NULL",
        "updated_at", "DATETIME NOT NULL"
    );

    // Field mapping from JavaFX to Spring Boot
    public static final Map<String, String> FIELD_MAPPING = Map.of(
        "title", "description",
        "completed", "completed",
        "created_date", "created_at",
        "updated_date", "updated_at"
        // Note: priority and description fields are not mapped (description gets concatenated)
    );

    /**
     * Get the field mapping for a JavaFX field
     */
    public Optional<String> getSpringBootField(String javaFxField) {
        return Optional.ofNullable(FIELD_MAPPING.get(javaFxField));
    }

    /**
     * Check if a JavaFX field can be mapped to Spring Boot
     */
    public boolean isFieldMappable(String javaFxField) {
        return FIELD_MAPPING.containsKey(javaFxField);
    }

    /**
     * Get all JavaFX fields that cannot be mapped
     */
    public Set<String> getUnmappableFields() {
        Set<String> allJavaFxFields = JAVAFX_SCHEMA.keySet();
        Set<String> mappableFields = FIELD_MAPPING.keySet();
        Set<String> unmappable = new HashSet<>(allJavaFxFields);
        unmappable.removeAll(mappableFields);
        return unmappable;
    }

    /**
     * Get schema differences summary
     */
    public String getSchemaDifferencesSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=== Schema Differences Analysis ===\n\n");

        summary.append("JavaFX Schema Fields:\n");
        JAVAFX_SCHEMA.forEach((field, type) ->
            summary.append(String.format("  - %s: %s\n", field, type)));

        summary.append("\nSpring Boot Schema Fields:\n");
        SPRING_BOOT_SCHEMA.forEach((field, type) ->
            summary.append(String.format("  - %s: %s\n", field, type)));

        summary.append("\nField Mappings:\n");
        FIELD_MAPPING.forEach((javaFx, springBoot) ->
            summary.append(String.format("  - %s → %s\n", javaFx, springBoot)));

        Set<String> unmappable = getUnmappableFields();
        if (!unmappable.isEmpty()) {
            summary.append("\nUnmapped JavaFX Fields (data will be lost):\n");
            unmappable.forEach(field ->
                summary.append(String.format("  - %s: %s\n", field, JAVAFX_SCHEMA.get(field))));
        }

        summary.append("\nData Type Conversions:\n");
        summary.append("  - completed: INTEGER (0/1) → BOOLEAN (true/false)\n");
        summary.append("  - title + description → description (concatenated)\n");
        summary.append("  - DATETIME → DATETIME (format conversion)\n");

        return summary.toString();
    }

    /**
     * Validate that required mappings exist
     */
    public boolean validateMappings() {
        boolean hasDescriptionMapping = FIELD_MAPPING.containsKey("title");
        boolean hasCompletedMapping = FIELD_MAPPING.containsKey("completed");
        boolean hasTimestampMappings = FIELD_MAPPING.containsKey("created_date") &&
                                      FIELD_MAPPING.containsKey("updated_date");

        if (!hasDescriptionMapping) {
            log.error("Missing mapping for title field (required for description)");
            return false;
        }

        if (!hasCompletedMapping) {
            log.error("Missing mapping for completed field");
            return false;
        }

        if (!hasTimestampMappings) {
            log.error("Missing mappings for timestamp fields");
            return false;
        }

        log.info("Schema mappings validation passed");
        return true;
    }

    /**
     * Get migration warnings and recommendations
     */
    public List<String> getMigrationWarnings() {
        List<String> warnings = new ArrayList<>();

        Set<String> unmappable = getUnmappableFields();
        if (!unmappable.isEmpty()) {
            warnings.add("The following JavaFX fields will not be migrated: " + String.join(", ", unmappable));
        }

        warnings.add("JavaFX 'title' field will be mapped to Spring Boot 'description' field");
        warnings.add("JavaFX 'description' field will be concatenated with title if present");
        warnings.add("JavaFX INTEGER completed (0/1) will be converted to BOOLEAN completed");
        warnings.add("JavaFX priority field will not be preserved in Spring Boot schema");

        return warnings;
    }
}
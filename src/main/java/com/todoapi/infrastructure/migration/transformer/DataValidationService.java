package com.todoapi.infrastructure.migration.transformer;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.migration.connector.JavaFxTodoDto;
import com.todoapi.infrastructure.repository.TodoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service for validating data integrity during and after migration.
 * Provides comprehensive validation of migrated data against source data.
 */
@Service
public class DataValidationService {
    private static final Logger log = LoggerFactory.getLogger(DataValidationService.class);

    private final TodoRepository todoRepository;

    @Autowired
    public DataValidationService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    /**
     * Validate that migrated data matches the source data
     */
    public ValidationReport validateMigration(List<JavaFxTodoDto> sourceTodos, List<Todo> migratedTodos) {
        log.info("Starting migration validation: {} source todos, {} migrated todos",
                sourceTodos.size(), migratedTodos.size());

        ValidationReport report = new ValidationReport();

        // Basic count validation
        report.setSourceCount(sourceTodos.size());
        report.setMigratedCount(migratedTodos.size());
        report.setCountMatches(sourceTodos.size() == migratedTodos.size());

        // Detailed validation
        validateFieldMappings(sourceTodos, migratedTodos, report);
        validateDataCompleteness(sourceTodos, migratedTodos, report);
        validateDataConsistency(sourceTodos, migratedTodos, report);

        // Calculate overall success
        report.setOverallSuccess(report.isCountMatches() &&
                                report.getFieldMappingErrors() == 0 &&
                                report.getCompletenessErrors() == 0);

        log.info("Validation completed: {}", report.getSummary());
        return report;
    }

    /**
     * Validate current database state against expected data
     */
    public ValidationReport validateDatabaseState(List<JavaFxTodoDto> expectedSource) {
        try {
            List<Todo> currentTodos = todoRepository.findAll();
            log.info("Validating database state: expected {} todos, found {} todos",
                    expectedSource.size(), currentTodos.size());

            // For database validation, we need to compare against what should be in the database
            // This is a simplified version - in practice you'd want to track the expected migrated data
            ValidationReport report = new ValidationReport();
            report.setSourceCount(expectedSource.size());
            report.setMigratedCount(currentTodos.size());
            report.setCountMatches(expectedSource.size() == currentTodos.size());

            // Basic checks
            long completedInSource = expectedSource.stream().mapToInt(JavaFxTodoDto::getCompleted).sum();
            long completedInDb = currentTodos.stream().mapToInt(todo -> todo.isCompleted() ? 1 : 0).sum();

            report.setCompletenessErrors((int) Math.abs(completedInSource - completedInDb));
            report.setOverallSuccess(report.isCountMatches() && report.getCompletenessErrors() == 0);

            return report;

        } catch (Exception e) {
            log.error("Error validating database state: {}", e.getMessage(), e);
            ValidationReport errorReport = new ValidationReport();
            errorReport.setOverallSuccess(false);
            errorReport.addError("Database validation failed: " + e.getMessage());
            return errorReport;
        }
    }

    /**
     * Validate field mappings between source and migrated data
     */
    private void validateFieldMappings(List<JavaFxTodoDto> sourceTodos, List<Todo> migratedTodos,
                                     ValidationReport report) {
        if (sourceTodos.size() != migratedTodos.size()) {
            report.addError("Cannot validate field mappings: different counts");
            return;
        }

        int mappingErrors = 0;

        for (int i = 0; i < sourceTodos.size(); i++) {
            JavaFxTodoDto source = sourceTodos.get(i);
            Todo migrated = migratedTodos.get(i);

            // Validate title → description mapping
            String expectedDescription = createExpectedDescription(source);
            if (!expectedDescription.equals(migrated.getDescription())) {
                mappingErrors++;
                log.warn("Description mapping error for todo '{}': expected '{}', got '{}'",
                        source.getTitle(), expectedDescription, migrated.getDescription());
            }

            // Validate completed status mapping
            if (source.isCompleted() != migrated.isCompleted()) {
                mappingErrors++;
                log.warn("Completed status mapping error for todo '{}': expected {}, got {}",
                        source.getTitle(), source.isCompleted(), migrated.isCompleted());
            }
        }

        report.setFieldMappingErrors(mappingErrors);
    }

    /**
     * Validate data completeness (no data loss)
     */
    private void validateDataCompleteness(List<JavaFxTodoDto> sourceTodos, List<Todo> migratedTodos,
                                        ValidationReport report) {
        // Check for null values
        long nullDescriptions = migratedTodos.stream()
                .mapToLong(todo -> todo.getDescription() == null ? 1 : 0)
                .sum();

        long nullCompleted = migratedTodos.stream()
                .mapToLong(todo -> 0) // isCompleted() always returns boolean, never null
                .sum();

        int completenessErrors = (int) (nullDescriptions + nullCompleted);
        report.setCompletenessErrors(completenessErrors);

        if (completenessErrors > 0) {
            log.warn("Data completeness errors: {} null descriptions, {} null completed statuses",
                    nullDescriptions, nullCompleted);
        }
    }

    /**
     * Validate data consistency (business rules)
     */
    private void validateDataConsistency(List<JavaFxTodoDto> sourceTodos, List<Todo> migratedTodos,
                                       ValidationReport report) {
        // Check for duplicate descriptions in migrated data
        Map<String, Long> descriptionCounts = migratedTodos.stream()
                .collect(Collectors.groupingBy(Todo::getDescription, Collectors.counting()));

        long duplicates = descriptionCounts.values().stream()
                .mapToLong(count -> count > 1 ? count - 1 : 0)
                .sum();

        if (duplicates > 0) {
            report.addWarning(String.format("Found %d duplicate descriptions in migrated data", duplicates));
        }

        // Check for empty descriptions
        long emptyDescriptions = migratedTodos.stream()
                .mapToLong(todo -> (todo.getDescription() == null || todo.getDescription().trim().isEmpty()) ? 1 : 0)
                .sum();

        if (emptyDescriptions > 0) {
            report.addWarning(String.format("Found %d todos with empty descriptions", emptyDescriptions));
        }

        report.setConsistencyWarnings(report.getWarnings().size());
    }

    /**
     * Create expected description from source todo (mimics transformer logic)
     */
    private String createExpectedDescription(JavaFxTodoDto source) {
        String title = source.getTitle();
        String description = source.getDescription();

        if (title == null || title.trim().isEmpty()) {
            return description != null ? description : "";
        }

        if (description == null || description.trim().isEmpty()) {
            return title;
        }

        return title + " - " + description;
    }

    /**
     * Validation report containing results and statistics
     */
    public static class ValidationReport {
        private int sourceCount;
        private int migratedCount;
        private boolean countMatches;
        private int fieldMappingErrors;
        private int completenessErrors;
        private int consistencyWarnings;
        private boolean overallSuccess;
        private final List<String> errors = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();

        // Getters and setters
        public int getSourceCount() { return sourceCount; }
        public void setSourceCount(int sourceCount) { this.sourceCount = sourceCount; }

        public int getMigratedCount() { return migratedCount; }
        public void setMigratedCount(int migratedCount) { this.migratedCount = migratedCount; }

        public boolean isCountMatches() { return countMatches; }
        public void setCountMatches(boolean countMatches) { this.countMatches = countMatches; }

        public int getFieldMappingErrors() { return fieldMappingErrors; }
        public void setFieldMappingErrors(int fieldMappingErrors) { this.fieldMappingErrors = fieldMappingErrors; }

        public int getCompletenessErrors() { return completenessErrors; }
        public void setCompletenessErrors(int completenessErrors) { this.completenessErrors = completenessErrors; }

        public int getConsistencyWarnings() { return consistencyWarnings; }
        public void setConsistencyWarnings(int consistencyWarnings) { this.consistencyWarnings = consistencyWarnings; }

        public boolean isOverallSuccess() { return overallSuccess; }
        public void setOverallSuccess(boolean overallSuccess) { this.overallSuccess = overallSuccess; }

        public List<String> getErrors() { return new ArrayList<>(errors); }
        public List<String> getWarnings() { return new ArrayList<>(warnings); }

        public void addError(String error) { this.errors.add(error); }
        public void addWarning(String warning) { this.warnings.add(warning); }

        public String getSummary() {
            return String.format("ValidationReport{success=%s, source=%d, migrated=%d, errors=%d, warnings=%d}",
                    overallSuccess, sourceCount, migratedCount, getTotalErrors(), warnings.size());
        }

        public int getTotalErrors() {
            return errors.size() + fieldMappingErrors + completenessErrors;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Validation Report:\n");
            sb.append(String.format("- Source Count: %d\n", sourceCount));
            sb.append(String.format("- Migrated Count: %d\n", migratedCount));
            sb.append(String.format("- Count Matches: %s\n", countMatches));
            sb.append(String.format("- Field Mapping Errors: %d\n", fieldMappingErrors));
            sb.append(String.format("- Completeness Errors: %d\n", completenessErrors));
            sb.append(String.format("- Consistency Warnings: %d\n", consistencyWarnings));
            sb.append(String.format("- Overall Success: %s\n", overallSuccess));

            if (!errors.isEmpty()) {
                sb.append("- Errors:\n");
                errors.forEach(error -> sb.append("  * ").append(error).append("\n"));
            }

            if (!warnings.isEmpty()) {
                sb.append("- Warnings:\n");
                warnings.forEach(warning -> sb.append("  * ").append(warning).append("\n"));
            }

            return sb.toString();
        }
    }
}
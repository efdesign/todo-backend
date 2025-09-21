package com.todoapi.infrastructure.migration.orchestrator;

import com.todoapi.domain.Todo;
import com.todoapi.infrastructure.migration.connector.JavaFxDatabaseConnector;
import com.todoapi.infrastructure.migration.connector.JavaFxTodoDto;
import com.todoapi.infrastructure.migration.extractor.TodoDataExtractor;
import com.todoapi.infrastructure.migration.loader.TodoDataLoader;
import com.todoapi.infrastructure.migration.transformer.SchemaAnalyzer;
import com.todoapi.infrastructure.migration.transformer.TodoDataTransformer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrator service that coordinates the entire JavaFX to Spring Boot migration process.
 * Manages the workflow from data extraction to loading with proper error handling and rollback.
 */
@Service
public class MigrationOrchestrator {
    private static final Logger log = LoggerFactory.getLogger(MigrationOrchestrator.class);

    private final JavaFxDatabaseConnector connector;
    private final TodoDataExtractor extractor;
    private final TodoDataTransformer transformer;
    private final TodoDataLoader loader;
    private final SchemaAnalyzer schemaAnalyzer;

    @Autowired
    public MigrationOrchestrator(JavaFxDatabaseConnector connector,
                                TodoDataExtractor extractor,
                                TodoDataTransformer transformer,
                                TodoDataLoader loader,
                                SchemaAnalyzer schemaAnalyzer) {
        this.connector = connector;
        this.extractor = extractor;
        this.transformer = transformer;
        this.loader = loader;
        this.schemaAnalyzer = schemaAnalyzer;
    }

    /**
     * Execute the complete migration process
     */
    public MigrationResult migrate(String javaFxDbPath, boolean clearExistingData) {
        log.info("=== Starting JavaFX to Spring Boot Migration ===");
        log.info("JavaFX Database: {}", javaFxDbPath);
        log.info("Clear Existing Data: {}", clearExistingData);

        MigrationResult result = new MigrationResult();
        result.setStartTime(LocalDateTime.now());

        try {
            // Phase 1: Pre-migration validation
            log.info("Phase 1: Pre-migration validation");
            if (!performPreMigrationChecks(javaFxDbPath, result)) {
                result.setStatus(MigrationStatus.FAILED);
                result.setErrorMessage("Pre-migration checks failed");
                return result;
            }

            // Phase 2: Data extraction
            log.info("Phase 2: Data extraction");
            List<JavaFxTodoDto> javaFxTodos = extractor.extractAllTodos(javaFxDbPath);
            result.setExtractedCount(javaFxTodos.size());
            log.info("Extracted {} todos from JavaFX database", javaFxTodos.size());

            // Phase 3: Data transformation
            log.info("Phase 3: Data transformation");
            List<Todo> springBootTodos = transformTodos(javaFxTodos, result);
            result.setTransformedCount(springBootTodos.size());
            log.info("Transformed {} todos for Spring Boot", springBootTodos.size());

            // Phase 4: Data loading
            log.info("Phase 4: Data loading");
            if (clearExistingData) {
                int clearedCount = loader.clearExistingTodos();
                result.setClearedCount(clearedCount);
                log.info("Cleared {} existing todos from Spring Boot database", clearedCount);
            }

            TodoDataLoader.LoadResult loadResult = loader.loadTodos(springBootTodos);
            result.setLoadedCount(loadResult.getSuccessCount());
            result.setFailedCount(loadResult.getFailureCount());

            // Phase 5: Post-migration validation
            log.info("Phase 5: Post-migration validation");
            TodoDataLoader.ValidationResult validationResult = loader.validateLoadedData(springBootTodos);
            result.setValidationPassed(validationResult.isSuccessful());

            // Determine final status
            if (loadResult.isSuccessful() && validationResult.isSuccessful()) {
                result.setStatus(MigrationStatus.COMPLETED);
                log.info("Migration completed successfully!");
            } else {
                result.setStatus(MigrationStatus.COMPLETED_WITH_ERRORS);
                log.warn("Migration completed with errors: {}", loadResult);
            }

        } catch (Exception e) {
            log.error("Migration failed with exception: {}", e.getMessage(), e);
            result.setStatus(MigrationStatus.FAILED);
            result.setErrorMessage(e.getMessage());
        }

        result.setEndTime(LocalDateTime.now());
        log.info("Migration finished. Result: {}", result);
        return result;
    }

    /**
     * Execute migration using default JavaFX database path
     */
    public MigrationResult migrate(boolean clearExistingData) {
        return migrate(null, clearExistingData);
    }

    /**
     * Perform pre-migration validation checks
     */
    private boolean performPreMigrationChecks(String dbPath, MigrationResult result) {
        try {
            // Check if JavaFX database exists and is accessible
            if (!connector.databaseExists(dbPath)) {
                result.setErrorMessage("JavaFX database file does not exist: " + dbPath);
                return false;
            }

            if (!connector.testConnection(dbPath)) {
                result.setErrorMessage("Cannot connect to JavaFX database");
                return false;
            }

            if (!connector.hasTodosTable(dbPath)) {
                result.setErrorMessage("JavaFX database does not contain todos table");
                return false;
            }

            // Get database statistics
            TodoDataExtractor.DatabaseStatistics stats = extractor.getStatistics(dbPath);
            result.setSourceStats(stats);

            // Validate schema mappings
            if (!schemaAnalyzer.validateMappings()) {
                result.setErrorMessage("Schema mapping validation failed");
                return false;
            }

            log.info("Pre-migration checks passed. Source database: {}", stats);
            return true;

        } catch (Exception e) {
            log.error("Error during pre-migration checks: {}", e.getMessage(), e);
            result.setErrorMessage("Pre-migration check failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Transform JavaFX todos to Spring Boot todos
     */
    private List<Todo> transformTodos(List<JavaFxTodoDto> javaFxTodos, MigrationResult result) {
        List<Todo> springBootTodos = new ArrayList<>();
        int transformationErrors = 0;

        for (JavaFxTodoDto javaFxTodo : javaFxTodos) {
            try {
                Todo springBootTodo = transformer.transform(javaFxTodo);

                if (springBootTodo != null) {
                    // Validate transformation
                    if (transformer.validateTransformation(javaFxTodo, springBootTodo)) {
                        springBootTodos.add(springBootTodo);
                    } else {
                        log.warn("Transformation validation failed for todo: {}", javaFxTodo.getTitle());
                        transformationErrors++;
                    }
                } else {
                    log.error("Transformation returned null for todo: {}", javaFxTodo.getTitle());
                    transformationErrors++;
                }

            } catch (Exception e) {
                log.error("Error transforming todo '{}': {}", javaFxTodo.getTitle(), e.getMessage(), e);
                transformationErrors++;
            }
        }

        result.setTransformationErrors(transformationErrors);
        return springBootTodos;
    }

    /**
     * Get migration status and progress information
     */
    public String getMigrationStatus() {
        StringBuilder status = new StringBuilder();
        status.append("Migration Components Status:\n");

        try {
            boolean dbExists = connector.databaseExists(null);
            status.append(String.format("- JavaFX Database: %s\n", dbExists ? "EXISTS" : "NOT FOUND"));

            if (dbExists) {
                boolean dbReady = extractor.isDatabaseReady(null);
                status.append(String.format("- Database Ready: %s\n", dbReady ? "YES" : "NO"));

                if (dbReady) {
                    TodoDataExtractor.DatabaseStatistics stats = extractor.getStatistics(null);
                    status.append(String.format("- Source Todos: %d\n", stats.getTotalTodos()));
                }
            }

            int targetCount = loader.getCurrentTodoCount();
            status.append(String.format("- Target Todos: %d\n", targetCount));

            boolean mappingsValid = schemaAnalyzer.validateMappings();
            status.append(String.format("- Schema Mappings: %s\n", mappingsValid ? "VALID" : "INVALID"));

        } catch (Exception e) {
            status.append("- Error getting status: ").append(e.getMessage()).append("\n");
        }

        return status.toString();
    }

    /**
     * Migration status enumeration
     */
    public enum MigrationStatus {
        NOT_STARTED,
        IN_PROGRESS,
        COMPLETED,
        COMPLETED_WITH_ERRORS,
        FAILED
    }

    /**
     * Result of a migration operation
     */
    public static class MigrationResult {
        private MigrationStatus status = MigrationStatus.NOT_STARTED;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private String errorMessage;

        // Statistics
        private TodoDataExtractor.DatabaseStatistics sourceStats;
        private int extractedCount;
        private int transformedCount;
        private int transformationErrors;
        private int clearedCount;
        private int loadedCount;
        private int failedCount;
        private boolean validationPassed;

        // Getters and setters
        public MigrationStatus getStatus() { return status; }
        public void setStatus(MigrationStatus status) { this.status = status; }

        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

        public TodoDataExtractor.DatabaseStatistics getSourceStats() { return sourceStats; }
        public void setSourceStats(TodoDataExtractor.DatabaseStatistics sourceStats) { this.sourceStats = sourceStats; }

        public int getExtractedCount() { return extractedCount; }
        public void setExtractedCount(int extractedCount) { this.extractedCount = extractedCount; }

        public int getTransformedCount() { return transformedCount; }
        public void setTransformedCount(int transformedCount) { this.transformedCount = transformedCount; }

        public int getTransformationErrors() { return transformationErrors; }
        public void setTransformationErrors(int transformationErrors) { this.transformationErrors = transformationErrors; }

        public int getClearedCount() { return clearedCount; }
        public void setClearedCount(int clearedCount) { this.clearedCount = clearedCount; }

        public int getLoadedCount() { return loadedCount; }
        public void setLoadedCount(int loadedCount) { this.loadedCount = loadedCount; }

        public int getFailedCount() { return failedCount; }
        public void setFailedCount(int failedCount) { this.failedCount = failedCount; }

        public boolean isValidationPassed() { return validationPassed; }
        public void setValidationPassed(boolean validationPassed) { this.validationPassed = validationPassed; }

        public boolean isSuccessful() {
            return status == MigrationStatus.COMPLETED || status == MigrationStatus.COMPLETED_WITH_ERRORS;
        }

        @Override
        public String toString() {
            return String.format("MigrationResult{status=%s, extracted=%d, transformed=%d, loaded=%d, failed=%d, validation=%s}",
                    status, extractedCount, transformedCount, loadedCount, failedCount, validationPassed);
        }
    }
}
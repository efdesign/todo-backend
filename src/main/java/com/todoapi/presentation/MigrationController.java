package com.todoapi.presentation;

import com.todoapi.infrastructure.migration.orchestrator.MigrationOrchestrator;
import com.todoapi.infrastructure.migration.transformer.SchemaAnalyzer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for data migration operations from JavaFX to Spring Boot.
 * Provides endpoints for triggering migration, checking status, and getting schema information.
 */
@RestController
@RequestMapping("/api/v1/migration")
@CrossOrigin(origins = "http://localhost:4200")
public class MigrationController {
    private static final Logger log = LoggerFactory.getLogger(MigrationController.class);

    private final MigrationOrchestrator orchestrator;
    private final SchemaAnalyzer schemaAnalyzer;

    @Autowired
    public MigrationController(MigrationOrchestrator orchestrator, SchemaAnalyzer schemaAnalyzer) {
        this.orchestrator = orchestrator;
        this.schemaAnalyzer = schemaAnalyzer;
    }

    /**
     * Get current migration status and system readiness
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getMigrationStatus() {
        log.info("Migration status requested");

        String status = orchestrator.getMigrationStatus();
        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("migrationReady", true);
        response.put("details", status);

        return ResponseEntity.ok(response);
    }

    /**
     * Get schema differences and mapping information
     */
    @GetMapping("/schema")
    public ResponseEntity<Map<String, Object>> getSchemaInfo() {
        log.info("Schema information requested");

        String summary = schemaAnalyzer.getSchemaDifferencesSummary();
        List<String> warnings = schemaAnalyzer.getMigrationWarnings();
        boolean mappingsValid = schemaAnalyzer.validateMappings();

        Map<String, Object> response = new HashMap<>();
        response.put("schemaSummary", summary);
        response.put("warnings", warnings);
        response.put("mappingsValid", mappingsValid);

        return ResponseEntity.ok(response);
    }

    /**
     * Execute data migration from JavaFX to Spring Boot
     */
    @PostMapping("/execute")
    public ResponseEntity<Map<String, Object>> executeMigration(
            @RequestParam(defaultValue = "true") boolean clearExistingData,
            @RequestParam(required = false) String javaFxDbPath) {

        log.info("Migration execution requested - clearExisting: {}, dbPath: {}", clearExistingData, javaFxDbPath);

        try {
            MigrationOrchestrator.MigrationResult result = orchestrator.migrate(javaFxDbPath, clearExistingData);

            Map<String, Object> response = new HashMap<>();
            response.put("success", result.isSuccessful());
            response.put("status", result.getStatus().toString());
            response.put("message", getResultMessage(result));

            Map<String, Object> statistics = new HashMap<>();
            statistics.put("extracted", result.getExtractedCount());
            statistics.put("transformed", result.getTransformedCount());
            statistics.put("loaded", result.getLoadedCount());
            statistics.put("failed", result.getFailedCount());
            statistics.put("transformationErrors", result.getTransformationErrors());
            statistics.put("cleared", result.getClearedCount());
            response.put("statistics", statistics);

            response.put("validationPassed", result.isValidationPassed());
            response.put("startTime", result.getStartTime());
            response.put("endTime", result.getEndTime());
            response.put("errorMessage", result.getErrorMessage());

            if (result.isSuccessful()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            log.error("Migration execution failed", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("status", "ERROR");
            errorResponse.put("message", "Migration failed: " + e.getMessage());
            errorResponse.put("error", e.getClass().getSimpleName());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * Validate migration readiness without executing
     */
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateMigration(
            @RequestParam(required = false) String javaFxDbPath) {

        log.info("Migration validation requested for dbPath: {}", javaFxDbPath);

        try {
            // This is a simplified validation - in a real implementation,
            // you might want to call orchestrator methods to do full validation
            String status = orchestrator.getMigrationStatus();
            boolean mappingsValid = schemaAnalyzer.validateMappings();

            boolean ready = status.contains("Database Ready: YES") && mappingsValid;

            Map<String, Object> response = new HashMap<>();
            response.put("ready", ready);
            response.put("status", status);
            response.put("mappingsValid", mappingsValid);
            response.put("warnings", schemaAnalyzer.getMigrationWarnings());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Migration validation failed", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("ready", false);
            errorResponse.put("error", "Validation failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Generate a user-friendly result message
     */
    private String getResultMessage(MigrationOrchestrator.MigrationResult result) {
        switch (result.getStatus()) {
            case COMPLETED:
                return String.format("Migration completed successfully! Migrated %d todos.",
                        result.getLoadedCount());
            case COMPLETED_WITH_ERRORS:
                return String.format("Migration completed with some errors. %d todos loaded, %d failed.",
                        result.getLoadedCount(), result.getFailedCount());
            case FAILED:
                return "Migration failed: " + result.getErrorMessage();
            default:
                return "Migration status: " + result.getStatus();
        }
    }
}
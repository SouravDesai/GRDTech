package com.eclipseditto.controller;

import java.util.concurrent.CompletionStage;

import org.eclipse.ditto.json.JsonObject;
import org.eclipse.ditto.policies.model.Policy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eclipseditto.service.ThingService;

@RestController
@RequestMapping("/api/v1")
public class PolicyController {

    private static final Logger logger = LoggerFactory.getLogger(PolicyController.class);

    @Autowired
    private ThingService thingService;

    // =========================================================================
    // Basic Policy CRUD
    // =========================================================================

    /**
     * GET /api/policies/{policyId} - Retrieve a Policy by policyId
     */
    @GetMapping("/policies/{policyId}")
    public CompletionStage<Policy> getPolicy(@PathVariable String policyId) {
        logger.info("GET /api/policies/{} - Retrieve policy request", policyId);
        return thingService.getPolicy(policyId);
    }

    /**
     * PUT /api/policies/{policyId} - Create or Update a Policy
     */
  @PutMapping("/policies/{policyId}")
public CompletionStage<Policy> putPolicy(
        @PathVariable String policyId,
        @RequestBody String jsonString) {

    logger.info(">>> API HIT: PUT /api/v1/policies/{}", policyId);
    logger.info(">>> REQUEST BODY: {}", jsonString);

    return thingService.putPolicy(policyId, jsonString);
}

    /**
     * DELETE /api/policies/{policyId} - Delete a Policy
     */
    @DeleteMapping("/policies/{policyId}")
    public CompletionStage<Void> deletePolicy(@PathVariable String policyId) {
        logger.info("DELETE /api/policies/{} - Delete policy request", policyId);
        return thingService.deletePolicy(policyId);
    }

    // =========================================================================
    // Token Integration Actions
    // =========================================================================

    /**
     * POST /api/policies/{policyId}/actions/activateTokenIntegration
     */
    @PostMapping("/policies/{policyId}/actions/activateTokenIntegration")
    public CompletionStage<JsonObject> activateTokenIntegration(@PathVariable String policyId) {
        logger.info("POST /api/policies/{}/actions/activateTokenIntegration", policyId);
        return thingService.activateTokenIntegration(policyId);
    }

    /**
     * POST /api/policies/{policyId}/actions/deactivateTokenIntegration
     */
    @PostMapping("/policies/{policyId}/actions/deactivateTokenIntegration")
    public CompletionStage<JsonObject> deactivateTokenIntegration(@PathVariable String policyId) {
        logger.info("POST /api/policies/{}/actions/deactivateTokenIntegration", policyId);
        return thingService.deactivateTokenIntegration(policyId);
    }

    /**
     * POST /api/policies/{policyId}/entries/{label}/actions/activateTokenIntegration
     */
    @PostMapping("/policies/{policyId}/entries/{label}/actions/activateTokenIntegration")
    public CompletionStage<JsonObject> activateTokenIntegrationForEntry(
            @PathVariable String policyId,
            @PathVariable String label) {
        logger.info("POST /api/policies/{}/entries/{}/actions/activateTokenIntegration", policyId, label);
        return thingService.activateTokenIntegrationForEntry(policyId, label);
    }

    /**
     * POST /api/policies/{policyId}/entries/{label}/actions/deactivateTokenIntegration
     */
    @PostMapping("/policies/{policyId}/entries/{label}/actions/deactivateTokenIntegration")
    public CompletionStage<JsonObject> deactivateTokenIntegrationForEntry(
            @PathVariable String policyId,
            @PathVariable String label) {
        logger.info("POST /api/policies/{}/entries/{}/actions/deactivateTokenIntegration", policyId, label);
        return thingService.deactivateTokenIntegrationForEntry(policyId, label);
    }

    // =========================================================================
    // Policy Entries
    // =========================================================================

    /**
     * GET /api/policies/{policyId}/entries - Get all entries
     */
    @GetMapping("/policies/{policyId}/entries")
    public CompletionStage<JsonObject> getPolicyEntries(@PathVariable String policyId) {
        logger.info("GET /api/policies/{}/entries", policyId);
        return thingService.getPolicyEntries(policyId);
    }

    /**
     * PUT /api/policies/{policyId}/entries - Update all entries
     */
    @PutMapping("/policies/{policyId}/entries")
    public CompletionStage<Policy> putPolicyEntries(@PathVariable String policyId, @RequestBody String jsonString) {
        logger.info("PUT /api/policies/{}/entries", policyId);
        return thingService.putPolicyEntries(policyId, jsonString);
    }

    /**
     * GET /api/policies/{policyId}/entries/{label} - Get a specific entry
     */
    @GetMapping("/policies/{policyId}/entries/{label}")
    public CompletionStage<JsonObject> getPolicyEntry(@PathVariable String policyId, @PathVariable String label) {
        logger.info("GET /api/policies/{}/entries/{}", policyId, label);
        return thingService.getPolicyEntry(policyId, label);
    }

    /**
     * PUT /api/policies/{policyId}/entries/{label} - Create or update an entry
     */
    @PutMapping("/policies/{policyId}/entries/{label}")
    public CompletionStage<Policy> putPolicyEntry(
            @PathVariable String policyId,
            @PathVariable String label,
            @RequestBody String jsonString) {
        logger.info("PUT /api/policies/{}/entries/{}", policyId, label);
        return thingService.putPolicyEntry(policyId, label, jsonString);
    }

    /**
     * DELETE /api/policies/{policyId}/entries/{label} - Delete an entry
     */
    @DeleteMapping("/policies/{policyId}/entries/{label}")
    public CompletionStage<Policy> deletePolicyEntry(@PathVariable String policyId, @PathVariable String label) {
        logger.info("DELETE /api/policies/{}/entries/{}", policyId, label);
        return thingService.deletePolicyEntry(policyId, label);
    }

    // =========================================================================
    // Policy Subjects
    // =========================================================================

    /**
     * GET /api/policies/{policyId}/entries/{label}/subjects - Get all subjects
     */
    @GetMapping("/policies/{policyId}/entries/{label}/subjects")
    public CompletionStage<JsonObject> getPolicySubjects(
            @PathVariable String policyId,
            @PathVariable String label) {
        logger.info("GET /api/policies/{}/entries/{}/subjects", policyId, label);
        return thingService.getPolicySubjects(policyId, label);
    }

    /**
     * PUT /api/policies/{policyId}/entries/{label}/subjects - Update all subjects
     */
    @PutMapping("/policies/{policyId}/entries/{label}/subjects")
    public CompletionStage<Policy> putPolicySubjects(
            @PathVariable String policyId,
            @PathVariable String label,
            @RequestBody String jsonString) {
        logger.info("PUT /api/policies/{}/entries/{}/subjects", policyId, label);
        return thingService.putPolicySubjects(policyId, label, jsonString);
    }

    /**
     * GET /api/policies/{policyId}/entries/{label}/subjects/{subjectId} - Get a specific subject
     */
    @GetMapping("/policies/{policyId}/entries/{label}/subjects/{subjectId}")
    public CompletionStage<JsonObject> getPolicySubject(
            @PathVariable String policyId,
            @PathVariable String label,
            @PathVariable String subjectId) {
        logger.info("GET /api/policies/{}/entries/{}/subjects/{}", policyId, label, subjectId);
        return thingService.getPolicySubject(policyId, label, subjectId);
    }

    /**
     * PUT /api/policies/{policyId}/entries/{label}/subjects/{subjectId} - Create or update a subject
     */
    @PutMapping("/policies/{policyId}/entries/{label}/subjects/{subjectId}")
    public CompletionStage<Policy> putPolicySubject(
            @PathVariable String policyId,
            @PathVariable String label,
            @PathVariable String subjectId,
            @RequestBody String jsonString) {
        logger.info("PUT /api/policies/{}/entries/{}/subjects/{}", policyId, label, subjectId);
        return thingService.putPolicySubject(policyId, label, subjectId, jsonString);
    }

    /**
     * DELETE /api/policies/{policyId}/entries/{label}/subjects/{subjectId} - Delete a subject
     */
    @DeleteMapping("/policies/{policyId}/entries/{label}/subjects/{subjectId}")
    public CompletionStage<Policy> deletePolicySubject(
            @PathVariable String policyId,
            @PathVariable String label,
            @PathVariable String subjectId) {
        logger.info("DELETE /api/policies/{}/entries/{}/subjects/{}", policyId, label, subjectId);
        return thingService.deletePolicySubject(policyId, label, subjectId);
    }

    // =========================================================================
    // Policy Resources
    // =========================================================================

    /**
     * GET /api/policies/{policyId}/entries/{label}/resources - Get all resources
     */
    @GetMapping("/policies/{policyId}/entries/{label}/resources")
    public CompletionStage<JsonObject> getPolicyResources(
            @PathVariable String policyId,
            @PathVariable String label) {
        logger.info("GET /api/policies/{}/entries/{}/resources", policyId, label);
        return thingService.getPolicyResources(policyId, label);
    }

    /**
     * PUT /api/policies/{policyId}/entries/{label}/resources - Update all resources
     */
    @PutMapping("/policies/{policyId}/entries/{label}/resources")
    public CompletionStage<Policy> putPolicyResources(
            @PathVariable String policyId,
            @PathVariable String label,
            @RequestBody String jsonString) {
        logger.info("PUT /api/policies/{}/entries/{}/resources", policyId, label);
        return thingService.putPolicyResources(policyId, label, jsonString);
    }

    /**
     * GET /api/policies/{policyId}/entries/{label}/resources/{resourcePath} - Get a specific resource
     */
    @GetMapping("/policies/{policyId}/entries/{label}/resources/**")
    public CompletionStage<JsonObject> getPolicyResource(
            @PathVariable String policyId,
            @PathVariable String label,
            jakarta.servlet.http.HttpServletRequest request) {
        String fullPath = request.getRequestURI();
        String resourcePath = fullPath.substring(fullPath.indexOf("/resources/") + "/resources/".length());
        logger.info("GET /api/policies/{}/entries/{}/resources/{}", policyId, label, resourcePath);
        return thingService.getPolicyResource(policyId, label, resourcePath);
    }

    /**
     * PUT /api/policies/{policyId}/entries/{label}/resources/{resourcePath} - Create or update a resource
     */
    @PutMapping("/policies/{policyId}/entries/{label}/resources/**")
    public CompletionStage<Policy> putPolicyResource(
            @PathVariable String policyId,
            @PathVariable String label,
            @RequestBody String jsonString,
            jakarta.servlet.http.HttpServletRequest request) {
        String fullPath = request.getRequestURI();
        String resourcePath = fullPath.substring(fullPath.indexOf("/resources/") + "/resources/".length());
        logger.info("PUT /api/policies/{}/entries/{}/resources/{}", policyId, label, resourcePath);
        return thingService.putPolicyResource(policyId, label, resourcePath, jsonString);
    }

    /**
     * DELETE /api/policies/{policyId}/entries/{label}/resources/{resourcePath} - Delete a resource
     */
    @DeleteMapping("/policies/{policyId}/entries/{label}/resources/**")
    public CompletionStage<Policy> deletePolicyResource(
            @PathVariable String policyId,
            @PathVariable String label,
            jakarta.servlet.http.HttpServletRequest request) {
        String fullPath = request.getRequestURI();
        String resourcePath = fullPath.substring(fullPath.indexOf("/resources/") + "/resources/".length());
        logger.info("DELETE /api/policies/{}/entries/{}/resources/{}", policyId, label, resourcePath);
        return thingService.deletePolicyResource(policyId, label, resourcePath);
    }

    // =========================================================================
    // Policy Imports
    // =========================================================================

    /**
     * GET /api/policies/{policyId}/imports - Get all imports
     */
    @GetMapping("/policies/{policyId}/imports")
    public CompletionStage<JsonObject> getPolicyImports(@PathVariable String policyId) {
        logger.info("GET /api/policies/{}/imports", policyId);
        return thingService.getPolicyImports(policyId);
    }

    /**
     * PUT /api/policies/{policyId}/imports - Update all imports
     */
    @PutMapping("/policies/{policyId}/imports")
    public CompletionStage<Policy> putPolicyImports(@PathVariable String policyId, @RequestBody String jsonString) {
        logger.info("PUT /api/policies/{}/imports", policyId);
        return thingService.putPolicyImports(policyId, jsonString);
    }

    /**
     * GET /api/policies/{policyId}/imports/{importedPolicyId} - Get a specific import
     */
    @GetMapping("/policies/{policyId}/imports/{importedPolicyId}")
    public CompletionStage<JsonObject> getPolicyImport(
            @PathVariable String policyId,
            @PathVariable String importedPolicyId) {
        logger.info("GET /api/policies/{}/imports/{}", policyId, importedPolicyId);
        return thingService.getPolicyImport(policyId, importedPolicyId);
    }

    /**
     * PUT /api/policies/{policyId}/imports/{importedPolicyId} - Create or update an import
     */
    @PutMapping("/policies/{policyId}/imports/{importedPolicyId}")
    public CompletionStage<Policy> putPolicyImport(
            @PathVariable String policyId,
            @PathVariable String importedPolicyId,
            @RequestBody String jsonString) {
        logger.info("PUT /api/policies/{}/imports/{}", policyId, importedPolicyId);
        return thingService.putPolicyImport(policyId, importedPolicyId, jsonString);
    }

    /**
     * DELETE /api/policies/{policyId}/imports/{importedPolicyId} - Delete an import
     */
    @DeleteMapping("/policies/{policyId}/imports/{importedPolicyId}")
    public CompletionStage<Policy> deletePolicyImport(
            @PathVariable String policyId,
            @PathVariable String importedPolicyId) {
        logger.info("DELETE /api/policies/{}/imports/{}", policyId, importedPolicyId);
        return thingService.deletePolicyImport(policyId, importedPolicyId);
    }

    // =========================================================================
    // WhoAmI and Check Permissions
    // =========================================================================

    /**
     * GET /api/whoami - Get current authenticated user information
     */
    @GetMapping("/whoami")
    public CompletionStage<JsonObject> whoAmI() {
        logger.info("GET /api/whoami");
        return thingService.whoAmI();
    }

    /**
     * POST /api/checkPermissions - Check permissions for resources
     */
    @PostMapping("/checkPermissions")
    public CompletionStage<JsonObject> checkPermissions(@RequestBody String jsonString) {
        logger.info("POST /api/checkPermissions");
        return thingService.checkPermissions(jsonString);
    }
}

package com.eclipseditto.controller;

import java.util.concurrent.CompletionStage;

import org.eclipse.ditto.json.JsonObject;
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
@RequestMapping("/api/v1/devops")
public class DevOpsController {

    private static final Logger logger = LoggerFactory.getLogger(DevOpsController.class);

    @Autowired
    private ThingService thingService;

    // =========================================================================
    // Logging Operations
    // =========================================================================

    /**
     * GET /devops/logging - Retrieve all currently configured log levels
     */
    @GetMapping("/logging")
    public CompletionStage<JsonObject> getAllLogLevels() {
        logger.info("GET /devops/logging - Retrieve all log levels");
        return thingService.getAllLogLevels();
    }

    /**
     * PUT /devops/logging - Update log levels
     */
    @PutMapping("/logging")
    public CompletionStage<JsonObject> updateAllLogLevels(@RequestBody String jsonString) {
        logger.info("PUT /devops/logging - Update all log levels");
        return thingService.updateAllLogLevels(jsonString);
    }

    /**
     * GET /devops/logging/{moduleName} - Retrieve currently configured log levels for a specific module
     */
    @GetMapping("/logging/{moduleName}")
    public CompletionStage<JsonObject> getModuleLogLevel(@PathVariable String moduleName) {
        logger.info("GET /devops/logging/{} - Retrieve log level for module", moduleName);
        return thingService.getModuleLogLevel(moduleName);
    }

    /**
     * PUT /devops/logging/{moduleName} - Update log levels for a specific module
     */
    @PutMapping("/logging/{moduleName}")
    public CompletionStage<JsonObject> updateModuleLogLevel(@PathVariable String moduleName,
                                                             @RequestBody String jsonString) {
        logger.info("PUT /devops/logging/{} - Update log level for module", moduleName);
        return thingService.updateModuleLogLevel(moduleName, jsonString);
    }

    
    // =========================================================================
    // Config Operations
    // =========================================================================

    /**
     * GET /devops/config - Retrieve the configuration at the specified path parameter
     */
    @GetMapping("/config")
    public CompletionStage<JsonObject> getConfig() {
        logger.info("GET /devops/config - Retrieve configuration");
        return thingService.getConfig();
    }

    /**
     * GET /devops/config/{moduleName}/{podName} - Retrieving the configuration of a specific service instance
     */
    @GetMapping("/config/{moduleName}/{podName}")
    public CompletionStage<JsonObject> getServiceInstanceConfig(@PathVariable String moduleName,
                                                                 @PathVariable String podName) {
        logger.info("GET /devops/config/{}/{} - Retrieve service instance config", moduleName, podName);
        return thingService.getServiceInstanceConfig(moduleName, podName);
    }

    // =========================================================================
    // Piggyback Operations
    // =========================================================================

    /**
     * POST /devops/piggyback - Send a piggyback command
     */
    @PostMapping("/piggyback")
    public CompletionStage<JsonObject> sendPiggybackCommand(@RequestBody String jsonString) {
        logger.info("POST /devops/piggyback - Send piggyback command");
        return thingService.sendPiggybackCommand(jsonString);
    }

    /**
     * POST /devops/piggyback/{serviceName} - Send a piggyback command to a specific service
     */
    @PostMapping("/piggyback/{serviceName}")
    public CompletionStage<JsonObject> sendPiggybackToService(@PathVariable String serviceName,
                                                               @RequestBody String jsonString) {
        logger.info("POST /devops/piggyback/{} - Send piggyback to service", serviceName);
        return thingService.sendPiggybackToService(serviceName, jsonString);
    }

    /**
     * POST /devops/piggyback/{serviceName}/{instanceIndex} - Send a piggyback command to a specific instance of service
     */
    @PostMapping("/piggyback/{serviceName}/{instanceIndex}")
    public CompletionStage<JsonObject> sendPiggybackToServiceInstance(@PathVariable String serviceName,
                                                                       @PathVariable String instanceIndex,
                                                                       @RequestBody String jsonString) {
        logger.info("POST /devops/piggyback/{}/{} - Send piggyback to service instance", serviceName, instanceIndex);
        return thingService.sendPiggybackToServiceInstance(serviceName, instanceIndex, jsonString);
    }

    // =========================================================================
    // WoT (Web of Things) Config Operations
    // =========================================================================

    /**
     * GET /devops/wot/config - Get the WoT validation config
     */
    @GetMapping("/wot/config")
    public CompletionStage<JsonObject> getWotConfig() {
        logger.info("GET /devops/wot/config - Get WoT config");
        return thingService.getWotConfig();
    }

    /**
     * PUT /devops/wot/config - Update the WoT validation config
     */
    @PutMapping("/wot/config")
    public CompletionStage<JsonObject> updateWotConfig(@RequestBody String jsonString) {
        logger.info("PUT /devops/wot/config - Update WoT config");
        return thingService.updateWotConfig(jsonString);
    }

    /**
     * DELETE /devops/wot/config - Delete the WoT validation config
     */
    @DeleteMapping("/wot/config")
    public CompletionStage<JsonObject> deleteWotConfig() {
        logger.info("DELETE /devops/wot/config - Delete WoT config");
        return thingService.deleteWotConfig();
    }

    /**
     * GET /devops/wot/config/merged - Get the merged WoT validation config
     */
    @GetMapping("/wot/config/merged")
    public CompletionStage<JsonObject> getMergedWotConfig() {
        logger.info("GET /devops/wot/config/merged - Get merged WoT config");
        return thingService.getMergedWotConfig();
    }

    /**
     * GET /devops/wot/config/dynamicConfigs - List all dynamic WoT validation config sections
     */
    @GetMapping("/wot/config/dynamicConfigs")
    public CompletionStage<JsonObject> getDynamicWotConfigs() {
        logger.info("GET /devops/wot/config/dynamicConfigs - List all dynamic configs");
        return thingService.getDynamicWotConfigs();
    }

    /**
     * GET /devops/wot/config/dynamicConfigs/{scopeId} - Get a dynamic WoT validation config section by scopeId
     */
    @GetMapping("/wot/config/dynamicConfigs/{scopeId}")
    public CompletionStage<JsonObject> getDynamicWotConfigByScope(@PathVariable String scopeId) {
        logger.info("GET /devops/wot/config/dynamicConfigs/{} - Get dynamic config by scope", scopeId);
        return thingService.getDynamicWotConfigByScope(scopeId);
    }

    /**
     * PUT /devops/wot/config/dynamicConfigs/{scopeId} - Create or update a dynamic WoT validation config section
     */
    @PutMapping("/wot/config/dynamicConfigs/{scopeId}")
    public CompletionStage<JsonObject> putDynamicWotConfig(@PathVariable String scopeId,
                                                            @RequestBody String jsonString) {
        logger.info("PUT /devops/wot/config/dynamicConfigs/{} - Create/Update dynamic config", scopeId);
        return thingService.putDynamicWotConfig(scopeId, jsonString);
    }

    /**
     * DELETE /devops/wot/config/dynamicConfigs/{scopeId} - Delete a dynamic WoT validation config section
     */
    @DeleteMapping("/wot/config/dynamicConfigs/{scopeId}")
    public CompletionStage<JsonObject> deleteDynamicWotConfig(@PathVariable String scopeId) {
        logger.info("DELETE /devops/wot/config/dynamicConfigs/{} - Delete dynamic config", scopeId);
        return thingService.deleteDynamicWotConfig(scopeId);
    }
}


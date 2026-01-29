
package com.eclipseditto.controller;

import java.util.concurrent.CompletionStage;

import org.eclipse.ditto.json.JsonObject;
import org.eclipse.ditto.json.JsonValue;
import org.eclipse.ditto.things.model.Thing;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eclipseditto.service.ThingService;

@RestController
@RequestMapping("/api/V1/things")
public class DittoController {

    private static final Logger logger = LoggerFactory.getLogger(DittoController.class);

    @Autowired
    private ThingService thingService;



    /**
     * GET /api/things - Retrieve all Things
     */
    @GetMapping
    public CompletionStage<java.util.List<Thing>> getAllThings() {
        logger.info("GET /api/things - Retrieve all things request");
        return thingService.getAllThings();
    }

    /**
     * POST /api/things - Create a new Thing
     * @param jsonString Thing JSON
     */
    @PostMapping
    public CompletionStage<Thing> createThing(@RequestBody String jsonString) {
        logger.info("POST /api/things - Create thing request received");
        return thingService.createThing(jsonString);
    }

    /**
     * GET /api/things/{thingId} - Retrieve a Thing by thingId
     * @param thingId Thing ID in format namespace:name
     */
    @GetMapping("/{thingId}")
    public CompletionStage<Thing> getThing(@PathVariable String thingId) {
        logger.info("GET /api/things/{} - Retrieve thing request", thingId);
        return thingService.getThing(thingId);
    }

    /**
     * PUT /api/things/{thingId} - Update a Thing
     * @param thingId Thing ID in format namespace:name
     * @param jsonString Updated Thing JSON
     * @return The updated Thing object
     */
    @PutMapping("/{thingId}")
    public CompletionStage<Thing> updateThing(@PathVariable String thingId, @RequestBody String jsonString) {
        logger.info("PUT /api/things/{} - Update thing request", thingId);
        return thingService.updateThing(thingId, jsonString);
    }

    /**
     * DELETE /api/things/{thingId} - Delete a Thing
     * @param thingId Thing ID in format namespace:name
     */
    @DeleteMapping("/{thingId}")
    public CompletionStage<Void> deleteThing(@PathVariable String thingId) {
        logger.info("DELETE /api/things/{} - Delete thing request", thingId);
        return thingService.deleteThing(thingId);
    }
       /**
     * GET /api/things/{thingId}?definition=... - Retrieve a Thing by thingId and definition
     */
    @GetMapping(path = "/{thingId}", params = "definition")
    public CompletionStage<Thing> getThingByIdAndDefinition(@PathVariable String thingId, @RequestParam String definition) {
        logger.info("GET /api/things/{}/?definition={} - Retrieve thing by id and definition", thingId, definition);
        return thingService.getThingByIdAndDefinition(thingId, definition);
    }

    /**
     * PUT /api/things/{thingId}?definition=... - Update a Thing by thingId and definition
     * @return The updated Thing object
     */
    @PutMapping(path = "/{thingId}", params = "definition")
    public CompletionStage<Thing> updateThingByIdAndDefinition(@PathVariable String thingId, @RequestParam String definition, @RequestBody String jsonString) {
        logger.info("PUT /api/things/{}/?definition={} - Update thing by id and definition", thingId, definition);
        return thingService.updateThingByIdAndDefinition(thingId, definition, jsonString);
    }

    /**
     * DELETE /api/things/{thingId}?definition=... - Delete a Thing by thingId and definition
     */
    @DeleteMapping(path = "/{thingId}", params = "definition")
    public CompletionStage<Void> deleteThingByIdAndDefinition(@PathVariable String thingId, @RequestParam String definition) {
        logger.info("DELETE /api/things/{}/?definition={} - Delete thing by id and definition", thingId, definition);
        return thingService.deleteThingByIdAndDefinition(thingId, definition);
    }
        /**
     * GET /api/things/{thingId}?attributeKey=...&attributeValue=... - Retrieve a Thing by thingId and attribute
     */
    @GetMapping(path = "/{thingId}", params = {"attributeKey", "attributeValue"})
    public CompletionStage<Thing> getThingByIdAndAttribute(@PathVariable String thingId, @RequestParam String attributeKey, @RequestParam String attributeValue) {
        logger.info("GET /api/things/{}/?attributeKey={}&attributeValue={} - Retrieve thing by id and attribute", thingId, attributeKey, attributeValue);
        return thingService.getThingByIdAndAttribute(thingId, attributeKey, attributeValue);
    }

    /**
     * PUT /api/things/{thingId}?attributeKey=...&attributeValue=... - Update a Thing by thingId and attribute
     * @return The updated Thing object
     */
    @PutMapping(path = "/{thingId}", params = {"attributeKey", "attributeValue"})
    public CompletionStage<Thing> updateThingByIdAndAttribute(@PathVariable String thingId, @RequestParam String attributeKey, @RequestParam String attributeValue, @RequestBody String jsonString) {
        logger.info("PUT /api/things/{}/?attributeKey={}&attributeValue={} - Update thing by id and attribute", thingId, attributeKey, attributeValue);
        return thingService.updateThingByIdAndAttribute(thingId, attributeKey, attributeValue, jsonString);
    }

    /**
     * DELETE /api/things/{thingId}?attributeKey=...&attributeValue=... - Delete a Thing by thingId and attribute
     */
    @DeleteMapping(path = "/{thingId}", params = {"attributeKey", "attributeValue"})
    public CompletionStage<Void> deleteThingByIdAndAttribute(@PathVariable String thingId, @RequestParam String attributeKey, @RequestParam String attributeValue) {
        logger.info("DELETE /api/things/{}/?attributeKey={}&attributeValue={} - Delete thing by id and attribute", thingId, attributeKey, attributeValue);
        return thingService.deleteThingByIdAndAttribute(thingId, attributeKey, attributeValue);
    }
        /**
     * GET /api/things/{thingId}?policyId=... - Retrieve a Thing by thingId and policyId
     */
    @GetMapping(path = "/{thingId}", params = "policyId")
    public CompletionStage<Thing> getThingByIdAndPolicyId(@PathVariable String thingId, @RequestParam String policyId) {
        logger.info("GET /api/things/{}/?policyId={} - Retrieve thing by id and policyId", thingId, policyId);
        return thingService.getThingByIdAndPolicyId(thingId, policyId);
    }

    /**
     * PUT /api/things/{thingId}?policyId=... - Update a Thing by thingId and policyId
     * @return The updated Thing object
     */
    @PutMapping(path = "/{thingId}", params = "policyId")
    public CompletionStage<Thing> updateThingByIdAndPolicyId(@PathVariable String thingId, @RequestParam String policyId, @RequestBody String jsonString) {
        logger.info("PUT /api/things/{}/?policyId={} - Update thing by id and policyId", thingId, policyId);
        return thingService.updateThingByIdAndPolicyId(thingId, policyId, jsonString);
    }

    /**
     * DELETE /api/things/{thingId}?policyId=... - Delete a Thing by thingId and policyId
     */
    @DeleteMapping(path = "/{thingId}", params = "policyId")
    public CompletionStage<Void> deleteThingByIdAndPolicyId(@PathVariable String thingId, @RequestParam String policyId) {
        logger.info("DELETE /api/things/{}/?policyId={} - Delete thing by id and policyId", thingId, policyId);
        return thingService.deleteThingByIdAndPolicyId(thingId, policyId);
    }

        /**
     * GET /api/things/{thingId}/features - Retrieve all features of a Thing by thingId
     */
    @GetMapping("/{thingId}/features")
    public CompletionStage<Object> getFeaturesByThingId(@PathVariable String thingId) {
        logger.info("GET /api/things/{}/features - Retrieve all features for thing", thingId);
        return thingService.getFeaturesByThingId(thingId);
    }

    /**
     * PUT /api/things/{thingId}/features - Update all features of a Thing by thingId
     */
    @PutMapping("/{thingId}/features")
    public CompletionStage<Object> updateFeaturesByThingId(@PathVariable String thingId, @RequestBody String jsonString) {
        logger.info("PUT /api/things/{}/features - Update all features for thing", thingId);
        return thingService.updateFeaturesByThingId(thingId, jsonString);
    }

    /**
     * DELETE /api/things/{thingId}/features - Delete all features of a Thing by thingId
     */
    @DeleteMapping("/{thingId}/features")
    public CompletionStage<Void> deleteFeaturesByThingId(@PathVariable String thingId) {
        logger.info("DELETE /api/things/{}/features - Delete all features for thing", thingId);
        return thingService.deleteFeaturesByThingId(thingId);
    }

    /**
     * GET /api/things/{thingId}/features/{featureId} - Retrieve a Thing by thingId and featureId
     */
    @GetMapping(path = "/{thingId}/features/{featureId}")
    public CompletionStage<Thing> getThingByIdAndFeatureId(@PathVariable String thingId,
                                                           @PathVariable String featureId) {
        logger.info("GET /api/things/{}/features/{} - Retrieve thing by id and featureId", thingId, featureId);
        return thingService.getThingByIdAndFeatureId(thingId, featureId);
    }

    /**
     * PUT /api/things/{thingId}/features/{featureId} - Create or Update a feature by thingId and featureId
     * If the feature doesn't exist, it will be created. If it exists, it will be updated.
     * @return The updated Thing object
     */
    @PutMapping(path = "/{thingId}/features/{featureId}")
    public CompletionStage<Thing> updateThingByIdAndFeatureId(@PathVariable String thingId,
                                                              @PathVariable String featureId,
                                                              @RequestBody String jsonString) {
        logger.info("PUT /api/things/{}/features/{} - Create or update feature", thingId, featureId);
        return thingService.updateThingByIdAndFeatureId(thingId, featureId, jsonString);
    }

    /**
     * DELETE /api/things/{thingId}/features/{featureId} - Delete a Thing by thingId and featureId
     */
    @DeleteMapping(path = "/{thingId}/features/{featureId}")
    public CompletionStage<Void> deleteThingByIdAndFeatureId(@PathVariable String thingId,
                                                              @PathVariable String featureId) {
        logger.info("DELETE /api/things/{}/features/{} - Delete thing by id and featureId", thingId, featureId);
        return thingService.deleteThingByIdAndFeatureId(thingId, featureId);
    }

    /**
     * GET /api/things/{thingId}/features/{featureId}/definition?definition=... - Retrieve a Thing by thingId, featureId and definition
     */
    @GetMapping(path = "/{thingId}/features/{featureId}/definition")
    public CompletionStage<Thing> getThingByIdFeatureIdAndDefinition(@PathVariable String thingId,
                                                                      @PathVariable String featureId,
                                                                      @RequestParam String definition) {
        logger.info("GET /api/things/{}/features/{}/definition?definition={} - Retrieve thing by id, featureId and definition", thingId, featureId, definition);
        return thingService.getThingByIdFeatureIdAndDefinition(thingId, featureId, definition);
    }

    /**
     * PUT /api/things/{thingId}/features/{featureId}/definition?definition=... - Update a Thing by thingId, featureId and definition
     * @return The updated Thing object
     */
    @PutMapping(path = "/{thingId}/features/{featureId}/definition")
    public CompletionStage<Thing> updateThingByIdFeatureIdAndDefinition(@PathVariable String thingId,
                                                                        @PathVariable String featureId,
                                                                        @RequestParam String definition,
                                                                        @RequestBody String jsonString) {
        logger.info("PUT /api/things/{}/features/{}/definition?definition={} - Update thing by id, featureId and definition", thingId, featureId, definition);
        return thingService.updateThingByIdFeatureIdAndDefinition(thingId, featureId, definition, jsonString);
    }

    /**
     * DELETE /api/things/{thingId}/features/{featureId}/definition?definition=... - Delete a Thing by thingId, featureId and definition
     */
    @DeleteMapping(path = "/{thingId}/features/{featureId}/definition")
    public CompletionStage<Void> deleteThingByIdFeatureIdAndDefinition(@PathVariable String thingId,
                                                                        @PathVariable String featureId,
                                                                        @RequestParam String definition) {
        logger.info("DELETE /api/things/{}/features/{}/definition?definition={} - Delete thing by id, featureId and definition", thingId, featureId, definition);
        return thingService.deleteThingByIdFeatureIdAndDefinition(thingId, featureId, definition);
    }

    // =========================================================================
    // Desired Properties Endpoints
    // =========================================================================

    /**
     * GET /api/things/{thingId}/features/{featureId}/desiredProperties - Get all desired properties
     */
    @GetMapping(path = "/{thingId}/features/{featureId}/desiredProperties")
    public CompletionStage<JsonObject> getAllDesiredProperties(@PathVariable String thingId,
                                                                @PathVariable String featureId) {
        logger.info("GET /api/things/{}/features/{}/desiredProperties - Get all desired properties", thingId, featureId);
        return thingService.getAllDesiredProperties(thingId, featureId);
    }

    /**
     * DELETE /api/things/{thingId}/features/{featureId}/desiredProperties - Delete all desired properties
     * @return The updated Thing object
     */
    @DeleteMapping(path = "/{thingId}/features/{featureId}/desiredProperties")
    public CompletionStage<Thing> deleteAllDesiredProperties(@PathVariable String thingId,
                                                              @PathVariable String featureId) {
        logger.info("DELETE /api/things/{}/features/{}/desiredProperties - Delete all desired properties", thingId, featureId);
        return thingService.deleteAllDesiredProperties(thingId, featureId);
    }

    /**
     * GET /api/things/{thingId}/features/{featureId}/desiredProperties/{propertyPath} - Get a specific desired property
     * Property path can be nested like "configInfo/status"
     */
    @GetMapping(path = "/{thingId}/features/{featureId}/desiredProperties/**")
    public CompletionStage<JsonValue> getDesiredProperty(@PathVariable String thingId,
                                                          @PathVariable String featureId,
                                                          jakarta.servlet.http.HttpServletRequest request) {
        // Extract the property path from the URL (everything after "desiredProperties/")
        String fullPath = request.getRequestURI();
        String propertyPath = fullPath.substring(fullPath.indexOf("/desiredProperties/") + "/desiredProperties/".length());
        logger.info("GET /api/things/{}/features/{}/desiredProperties/{} - Get desired property", thingId, featureId, propertyPath);
        return thingService.getDesiredProperty(thingId, featureId, propertyPath);
    }

    /**
     * PUT /api/things/{thingId}/features/{featureId}/desiredProperties/{propertyPath} - Update a specific desired property
     * Property path can be nested like "configInfo/status"
     * @return The updated Thing object
     * 
     * Example: PUT /api/things/org.example:myThing/features/device1/desiredProperties/configInfo/status
     * Body: "active"
     */
    @PutMapping(path = "/{thingId}/features/{featureId}/desiredProperties/**")
    public CompletionStage<Thing> putDesiredProperty(@PathVariable String thingId,
                                                      @PathVariable String featureId,
                                                      @RequestBody String jsonValue,
                                                      jakarta.servlet.http.HttpServletRequest request) {
        // Extract the property path from the URL (everything after "desiredProperties/")
        String fullPath = request.getRequestURI();
        String propertyPath = fullPath.substring(fullPath.indexOf("/desiredProperties/") + "/desiredProperties/".length());
        logger.info("PUT /api/things/{}/features/{}/desiredProperties/{} - Update desired property", thingId, featureId, propertyPath);
        return thingService.putDesiredProperty(thingId, featureId, propertyPath, jsonValue);
    }

    /**
     * DELETE /api/things/{thingId}/features/{featureId}/desiredProperties/{propertyPath} - Delete a specific desired property
     * Property path can be nested like "configInfo/status"
     * @return The updated Thing object
     */
    @DeleteMapping(path = "/{thingId}/features/{featureId}/desiredProperties/**")
    public CompletionStage<Thing> deleteDesiredProperty(@PathVariable String thingId,
                                                         @PathVariable String featureId,
                                                         jakarta.servlet.http.HttpServletRequest request) {
        // Extract the property path from the URL (everything after "desiredProperties/")
        String fullPath = request.getRequestURI();
        String propertyPath = fullPath.substring(fullPath.indexOf("/desiredProperties/") + "/desiredProperties/".length());
        logger.info("DELETE /api/things/{}/features/{}/desiredProperties/{} - Delete desired property", thingId, featureId, propertyPath);
        return thingService.deleteDesiredProperty(thingId, featureId, propertyPath);
    }

    /**
     * PATCH /api/things/{thingId}/features/{featureId}/desiredProperties/{propertyPath} - Patch a specific desired property
     * Uses PATCH semantics - only updates the specified property without affecting others.
     * Property path can be nested like "configInfo/status"
     * @return Only the updated property value (not the entire Thing)
     * 
     * Example: PATCH /api/things/org.example:myThing/features/device1/desiredProperties/status
     * Body: "active"
     * Response: "active"
     */
    @PatchMapping(path = "/{thingId}/features/{featureId}/desiredProperties/**")
    public CompletionStage<JsonValue> patchDesiredProperty(@PathVariable String thingId,
                                                            @PathVariable String featureId,
                                                            @RequestBody String jsonValue,
                                                            jakarta.servlet.http.HttpServletRequest request) {
        // Extract the property path from the URL (everything after "desiredProperties/")
        String fullPath = request.getRequestURI();
        String propertyPath = fullPath.substring(fullPath.indexOf("/desiredProperties/") + "/desiredProperties/".length());
        logger.info("PATCH /api/things/{}/features/{}/desiredProperties/{} - Patch desired property", thingId, featureId, propertyPath);
        return thingService.patchDesiredProperty(thingId, featureId, propertyPath, jsonValue);
    }

    // =========================================================================
    // Thing Inbox/Outbox Messaging Endpoints
    // =========================================================================

    /**
     * POST /api/things/{thingId}/inbox/claim - Claim a specific thing to gain access
     * Initiates claiming a specific thing in order to gain access.
     * 
     * @param thingId Thing ID in format namespace:name
     * @param claimPayload Optional claim payload (JSON)
     * @return Response indicating the claim status
     */
    @PostMapping("/{thingId}/inbox/claim")
    public CompletionStage<JsonObject> claimThing(@PathVariable String thingId,
                                                   @RequestBody(required = false) String claimPayload) {
        logger.info("POST /api/things/{}/inbox/claim - Claim thing request", thingId);
        return thingService.claimThing(thingId, claimPayload);
    }

    /**
     * POST /api/things/{thingId}/inbox/messages/{messageSubject} - Send a message TO a specific thing
     * Sends a message to a thing's inbox.
     * 
     * @param thingId Thing ID in format namespace:name
     * @param messageSubject The subject of the message
     * @param messagePayload The message payload (JSON)
     * @return Response indicating the message status
     */
    @PostMapping("/{thingId}/inbox/messages/{messageSubject}")
    public CompletionStage<JsonObject> sendMessageToThing(@PathVariable String thingId,
                                                           @PathVariable String messageSubject,
                                                           @RequestBody(required = false) String messagePayload) {
        logger.info("POST /api/things/{}/inbox/messages/{} - Send message to thing", thingId, messageSubject);
        return thingService.sendMessageToThing(thingId, messageSubject, messagePayload);
    }

    /**
     * POST /api/things/{thingId}/outbox/messages/{messageSubject} - Send a message FROM a specific thing
     * Sends a message from a thing's outbox.
     * 
     * @param thingId Thing ID in format namespace:name
     * @param messageSubject The subject of the message
     * @param messagePayload The message payload (JSON)
     * @return Response indicating the message status
     */
    @PostMapping("/{thingId}/outbox/messages/{messageSubject}")
    public CompletionStage<JsonObject> sendMessageFromThing(@PathVariable String thingId,
                                                             @PathVariable String messageSubject,
                                                             @RequestBody(required = false) String messagePayload) {
        logger.info("POST /api/things/{}/outbox/messages/{} - Send message from thing", thingId, messageSubject);
        return thingService.sendMessageFromThing(thingId, messageSubject, messagePayload);
    }

    /**
     * POST /api/things/{thingId}/features/{featureId}/inbox/messages/{messageSubject} - Send a message TO a specific feature
     * Sends a message to a feature's inbox.
     * 
     * @param thingId Thing ID in format namespace:name
     * @param featureId Feature ID
     * @param messageSubject The subject of the message
     * @param messagePayload The message payload (JSON)
     * @return Response indicating the message status
     */
    @PostMapping("/{thingId}/features/{featureId}/inbox/messages/{messageSubject}")
    public CompletionStage<JsonObject> sendMessageToFeature(@PathVariable String thingId,
                                                             @PathVariable String featureId,
                                                             @PathVariable String messageSubject,
                                                             @RequestBody(required = false) String messagePayload) {
        logger.info("POST /api/things/{}/features/{}/inbox/messages/{} - Send message to feature", thingId, featureId, messageSubject);
        return thingService.sendMessageToFeature(thingId, featureId, messageSubject, messagePayload);
    }

    /**
     * POST /api/things/{thingId}/features/{featureId}/outbox/messages/{messageSubject} - Send a message FROM a specific feature
     * Sends a message from a feature's outbox.
     * 
     * @param thingId Thing ID in format namespace:name
     * @param featureId Feature ID
     * @param messageSubject The subject of the message
     * @param messagePayload The message payload (JSON)
     * @return Response indicating the message status
     */
    @PostMapping("/{thingId}/features/{featureId}/outbox/messages/{messageSubject}")
    public CompletionStage<JsonObject> sendMessageFromFeature(@PathVariable String thingId,
                                                               @PathVariable String featureId,
                                                               @PathVariable String messageSubject,
                                                               @RequestBody(required = false) String messagePayload) {
        logger.info("POST /api/things/{}/features/{}/outbox/messages/{} - Send message from feature", thingId, featureId, messageSubject);
        return thingService.sendMessageFromFeature(thingId, featureId, messageSubject, messagePayload);
    }

}
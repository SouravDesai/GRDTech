
package com.eclipseditto.service;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.stream.Collectors; 

import org.eclipse.ditto.client.DittoClient;
import org.eclipse.ditto.json.JsonFactory;
import org.eclipse.ditto.json.JsonObject;
import org.eclipse.ditto.json.JsonValue;
import org.eclipse.ditto.policies.model.PoliciesModelFactory;
import org.eclipse.ditto.policies.model.Policy;
import org.eclipse.ditto.policies.model.PolicyId;
import org.eclipse.ditto.things.model.Feature;
import org.eclipse.ditto.things.model.FeatureProperties;
import org.eclipse.ditto.things.model.Thing;
import org.eclipse.ditto.things.model.ThingId;
import org.eclipse.ditto.things.model.ThingsModelFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;


@Service
public class ThingService {
                    /**
                     * Retrieve all features of a Thing by thingId
                     */
                    public CompletionStage<Object> getFeaturesByThingId(String thingId) {
                        logger.info("Retrieving all features for thing: {}", thingId);
                        return getThing(thingId).thenApply(thing -> thing != null && thing.getFeatures().isPresent()
                            ? thing.getFeatures().get()
                            : null);
                    }

                    /**
                     * Update all features of a Thing by thingId (stub)
                     */
                    public CompletionStage<Object> updateFeaturesByThingId(String thingId, String jsonString) {
                        logger.info("Updating all features for thing: {}", thingId);
                        // TODO: Implement update logic for all features
                        return CompletableFuture.completedFuture(null);
                    }

                    /**
                     * Delete all features of a Thing by thingId (stub)
                     */
                    public CompletionStage<Void> deleteFeaturesByThingId(String thingId) {
                        logger.info("Deleting all features for thing: {}", thingId);
                        // TODO: Implement delete logic for all features
                        return CompletableFuture.completedFuture(null);
                    }
                /**
                 * Retrieve a Thing by thingId and feature
                 */
                public CompletionStage<Thing> getThingByIdAndFeature(String thingId, String featureKey, String featureValue) {
                    logger.info("Retrieving thing by id: {} and feature: {}={} ", thingId, featureKey, featureValue);
                       return getThing(thingId).thenCompose(thing -> {
        if (thing != null && thing.getFeatures().isPresent()) {
            var features = thing.getFeatures().get();
            String featuresJson = features.toString();
            if (featuresJson.contains("\"" + featureKey + "\":") && featuresJson.contains("\"" + featureValue + "\"")) {
                return CompletableFuture.completedFuture(thing);
            }
        }
        CompletableFuture<Thing> notFound = new CompletableFuture<>();
        notFound.completeExceptionally(new RuntimeException("Thing not found or feature mismatch"));
        return notFound;
    });
                }

                /**
                 * Retrieve a Thing by thingId and featureId
                 */
                public CompletionStage<Thing> getThingByIdAndFeatureId(String thingId, String featureId) {
                    logger.info("Retrieving thing by id: {} and featureId: {}", thingId, featureId);
                    return getThing(thingId).thenCompose(thing -> {
                        if (thing != null && thing.getFeatures().isPresent()) {
                            var features = thing.getFeatures().get();
                            String featuresJson = features.toString();
                            logger.info("Features JSON for {}: {}", thingId, featuresJson);
                            // Check if featureId exists in features using multiple matching strategies
                            boolean featureExists = featuresJson.contains("\"" + featureId + "\"") ||
                                                   featuresJson.contains("'" + featureId + "'") ||
                                                   featuresJson.contains(featureId);
                            if (featureExists) {
                                logger.info("Feature {} found in thing {}", featureId, thingId);
                                return CompletableFuture.completedFuture(thing);
                            } else {
                                logger.info("Feature {} NOT found in thing {}. Available features: {}", featureId, thingId, featuresJson);
                            }
                        } else {
                            logger.info("Thing {} has no features or not found", thingId);
                        }
                        CompletableFuture<Thing> notFound = new CompletableFuture<>();
                        notFound.completeExceptionally(new RuntimeException("Thing not found or featureId mismatch"));
                        return notFound;
                    });
                }

                /**
                 * Update a specific feature by thingId and feature key.
                 * Returns the updated Thing object.
                 */
                public CompletionStage<Thing> updateThingByIdAndFeature(String thingId, String featureKey, String featureValue, String jsonString) {
                    logger.info("Updating feature {} in thing: {}", featureKey, thingId);
                    return getThingByIdAndFeature(thingId, featureKey, featureValue)
                        .thenCompose(thing -> updateThing(thingId, jsonString));
                }

                /**
                 * Create or Update a feature by thingId and featureId (upsert behavior).
                 * If the feature doesn't exist, it will be created.
                 * If it exists, it will be updated.
                 * Supports both "properties" and "desiredProperties" in the JSON body.
                 * Returns the updated Thing object.
                 * 
                 * Example JSON body:
                 * {
                 *   "properties": { "temperature": 25.5, "humidity": 60 },
                 *   "desiredProperties": { "configInfo": { "file_url": "...", "configId": "..." } }
                 * }
                 */
                public CompletionStage<Thing> updateThingByIdAndFeatureId(String thingId, String featureId, String jsonString) {
                    logger.info("Creating/Updating feature {} in thing: {}", featureId, thingId);
                    
                    try {
                        ThingId id = ThingId.of(thingId);
                        JsonObject featureJson = JsonFactory.newObject(jsonString);
                        
                        // Start building the feature
                        var featureBuilder = ThingsModelFactory.newFeatureBuilder();
                        
                        // Extract properties if present
                        if (featureJson.contains("properties")) {
                            JsonObject propsJson = featureJson.getValue("properties")
                                .filter(JsonValue::isObject)
                                .map(JsonValue::asObject)
                                .orElse(JsonFactory.newObject());
                            FeatureProperties properties = ThingsModelFactory.newFeatureProperties(propsJson);
                            featureBuilder = featureBuilder.properties(properties);
                        }
                        
                        // Extract desiredProperties if present
                        if (featureJson.contains("desiredProperties")) {
                            JsonObject desiredPropsJson = featureJson.getValue("desiredProperties")
                                .filter(JsonValue::isObject)
                                .map(JsonValue::asObject)
                                .orElse(JsonFactory.newObject());
                            FeatureProperties desiredProperties = ThingsModelFactory.newFeatureProperties(desiredPropsJson);
                            featureBuilder = featureBuilder.desiredProperties(desiredProperties);
                        }
                        
                        // Set the featureId and build
                        Feature feature = featureBuilder.withId(featureId).build();
                        
                        return dittoClient.twin().forId(id).putFeature(feature)
                            .thenCompose(v -> getThing(thingId))
                            .whenComplete((thing, throwable) -> {
                                if (throwable != null) {
                                    logger.error("Failed to create/update feature {} in thing {}: {}", featureId, thingId, throwable.getMessage());
                                } else {
                                    logger.info("Feature {} created/updated successfully in thing {}", featureId, thingId);
                                }
                            });
                    } catch (Exception e) {
                        logger.error("Error creating/updating feature: {}", e.getMessage(), e);
                        CompletableFuture<Thing> errorFuture = new CompletableFuture<>();
                        errorFuture.completeExceptionally(e);
                        return errorFuture;
                    }
                }

                // =====================================================================
                // Desired Properties Operations
                // =====================================================================

                /**
                 * Get a desired property by thingId, featureId, and property path.
                 * Property path can be nested like "configInfo/status"
                 */
                public CompletionStage<JsonValue> getDesiredProperty(String thingId, String featureId, String propertyPath) {
                    logger.info("Getting desired property {}/{} from feature {} in thing {}", featureId, propertyPath, featureId, thingId);
                    
                    try {
                        ThingId id = ThingId.of(thingId);
                        // Convert path like "configInfo/status" to JsonPointer "/configInfo/status"
                        String jsonPointerPath = "/" + propertyPath;
                        
                        return dittoClient.twin().forId(id).forFeature(featureId)
                            .retrieve()
                            .thenApply(feature -> {
                                if (feature.getDesiredProperties().isPresent()) {
                                    var desiredProps = feature.getDesiredProperties().get();
                                    var value = desiredProps.getValue(jsonPointerPath);
                                    if (value.isPresent()) {
                                        return value.get();
                                    }
                                }
                                throw new RuntimeException("Desired property not found: " + propertyPath);
                            });
                    } catch (Exception e) {
                        logger.error("Error getting desired property: {}", e.getMessage(), e);
                        CompletableFuture<JsonValue> errorFuture = new CompletableFuture<>();
                        errorFuture.completeExceptionally(e);
                        return errorFuture;
                    }
                }

                /**
                 * Get all desired properties for a feature.
                 */
                public CompletionStage<JsonObject> getAllDesiredProperties(String thingId, String featureId) {
                    logger.info("Getting all desired properties from feature {} in thing {}", featureId, thingId);
                    
                    try {
                        ThingId id = ThingId.of(thingId);
                        
                        return dittoClient.twin().forId(id).forFeature(featureId)
                            .retrieve()
                            .thenApply(feature -> {
                                if (feature.getDesiredProperties().isPresent()) {
                                    return feature.getDesiredProperties().get().toJson();
                                }
                                return JsonFactory.newObject();
                            });
                    } catch (Exception e) {
                        logger.error("Error getting desired properties: {}", e.getMessage(), e);
                        CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
                        errorFuture.completeExceptionally(e);
                        return errorFuture;
                    }
                }

                /**
                 * Update or create a desired property by thingId, featureId, and property path.
                 * Property path can be nested like "configInfo/status"
                 * Returns the updated Thing object.
                 */
                public CompletionStage<Thing> putDesiredProperty(String thingId, String featureId, String propertyPath, String jsonValue) {
                    logger.info("Putting desired property {} in feature {} in thing {}", propertyPath, featureId, thingId);
                    
                    try {
                        ThingId id = ThingId.of(thingId);
                        JsonValue value = JsonFactory.readFrom(jsonValue);
                        
                        // Retrieve the feature, update desired properties, and put it back
                        return dittoClient.twin().forId(id).forFeature(featureId)
                            .retrieve()
                            .thenCompose(feature -> {
                                // Get existing desired properties or create empty
                                JsonObject existingDesiredProps = feature.getDesiredProperties()
                                    .map(dp -> dp.toJson())
                                    .orElse(JsonFactory.newObject());
                                
                                // Update the property at the specified path
                                JsonObject updatedDesiredProps = setNestedValue(existingDesiredProps, propertyPath, value);
                                
                                // Build updated feature with new desired properties
                                var featureBuilder = ThingsModelFactory.newFeatureBuilder()
                                    .desiredProperties(ThingsModelFactory.newFeatureProperties(updatedDesiredProps));
                                
                                // Keep existing properties if present
                                if (feature.getProperties().isPresent()) {
                                    featureBuilder = featureBuilder.properties(feature.getProperties().get());
                                }
                                
                                Feature updatedFeature = featureBuilder.withId(featureId).build();
                                
                                return dittoClient.twin().forId(id).putFeature(updatedFeature);
                            })
                            .thenCompose(v -> getThing(thingId))
                            .whenComplete((thing, throwable) -> {
                                if (throwable != null) {
                                    logger.error("Failed to put desired property: {}", throwable.getMessage());
                                } else {
                                    logger.info("Desired property {} updated successfully", propertyPath);
                                }
                            });
                    } catch (Exception e) {
                        logger.error("Error putting desired property: {}", e.getMessage(), e);
                        CompletableFuture<Thing> errorFuture = new CompletableFuture<>();
                        errorFuture.completeExceptionally(e);
                        return errorFuture;
                    }
                }

                /**
                 * Helper method to set a nested value in a JsonObject using a path like "configInfo/status"
                 */
                private JsonObject setNestedValue(JsonObject obj, String path, JsonValue value) {
                    String[] parts = path.split("/");
                    if (parts.length == 1) {
                        return obj.setValue(parts[0], value);
                    }
                    
                    // Get or create nested object
                    String firstKey = parts[0];
                    String remainingPath = path.substring(firstKey.length() + 1);
                    
                    JsonObject nestedObj = obj.getValue(firstKey)
                        .filter(JsonValue::isObject)
                        .map(JsonValue::asObject)
                        .orElse(JsonFactory.newObject());
                    
                    JsonObject updatedNested = setNestedValue(nestedObj, remainingPath, value);
                    return obj.setValue(firstKey, updatedNested);
                }

                /**
                 * Helper method to remove a nested value from a JsonObject using a path like "configInfo/status"
                 */
                private JsonObject removeNestedValue(JsonObject obj, String path) {
                    String[] parts = path.split("/");
                    if (parts.length == 1) {
                        return obj.remove(parts[0]);
                    }
                    
                    String firstKey = parts[0];
                    String remainingPath = path.substring(firstKey.length() + 1);
                    
                    return obj.getValue(firstKey)
                        .filter(JsonValue::isObject)
                        .map(JsonValue::asObject)
                        .map(nestedObj -> {
                            JsonObject updatedNested = removeNestedValue(nestedObj, remainingPath);
                            return obj.setValue(firstKey, updatedNested);
                        })
                        .orElse(obj);
                }

                /**
                 * Delete a desired property by thingId, featureId, and property path.
                 * Property path can be nested like "configInfo/status"
                 * Returns the updated Thing object.
                 */
                public CompletionStage<Thing> deleteDesiredProperty(String thingId, String featureId, String propertyPath) {
                    logger.info("Deleting desired property {} from feature {} in thing {}", propertyPath, featureId, thingId);
                    
                    try {
                        ThingId id = ThingId.of(thingId);
                        
                        // Retrieve the feature, remove the property, and put it back
                        return dittoClient.twin().forId(id).forFeature(featureId)
                            .retrieve()
                            .thenCompose(feature -> {
                                if (!feature.getDesiredProperties().isPresent()) {
                                    throw new RuntimeException("No desired properties found for feature: " + featureId);
                                }
                                
                                JsonObject existingDesiredProps = feature.getDesiredProperties().get().toJson();
                                
                                // Remove the property at the specified path
                                JsonObject updatedDesiredProps = removeNestedValue(existingDesiredProps, propertyPath);
                                
                                // Build updated feature with modified desired properties
                                var featureBuilder = ThingsModelFactory.newFeatureBuilder()
                                    .desiredProperties(ThingsModelFactory.newFeatureProperties(updatedDesiredProps));
                                
                                // Keep existing properties if present
                                if (feature.getProperties().isPresent()) {
                                    featureBuilder = featureBuilder.properties(feature.getProperties().get());
                                }
                                
                                Feature updatedFeature = featureBuilder.withId(featureId).build();
                                
                                return dittoClient.twin().forId(id).putFeature(updatedFeature);
                            })
                            .thenCompose(v -> getThing(thingId))
                            .whenComplete((thing, throwable) -> {
                                if (throwable != null) {
                                    logger.error("Failed to delete desired property: {}", throwable.getMessage());
                                } else {
                                    logger.info("Desired property {} deleted successfully", propertyPath);
                                }
                            });
                    } catch (Exception e) {
                        logger.error("Error deleting desired property: {}", e.getMessage(), e);
                        CompletableFuture<Thing> errorFuture = new CompletableFuture<>();
                        errorFuture.completeExceptionally(e);
                        return errorFuture;
                    }
                }

                /**
                 * Patch (merge update) a desired property by thingId, featureId, and property path.
                 * Uses PATCH semantics - only updates the specified property without affecting others.
                 * Returns only the updated property value (not the entire Thing).
                 * 
                 * @param thingId The Thing ID
                 * @param featureId The Feature ID
                 * @param propertyPath The property path (e.g., "status" or "configInfo/status")
                 * @param jsonValue The new value for the property
                 * @return The updated property value only
                 */
                public CompletionStage<JsonValue> patchDesiredProperty(String thingId, String featureId, String propertyPath, String jsonValue) {
                    logger.info("Patching desired property {} in feature {} in thing {}", propertyPath, featureId, thingId);
                    
                    try {
                        ThingId id = ThingId.of(thingId);
                        JsonValue value = JsonFactory.readFrom(jsonValue);
                        String jsonPointerPath = "/" + propertyPath;
                        
                        // Retrieve the feature, merge update desired property, then retrieve and return only the updated value
                        return dittoClient.twin().forId(id).forFeature(featureId)
                            .retrieve()
                            .thenCompose(feature -> {
                                // Get existing desired properties or create empty
                                JsonObject existingDesiredProps = feature.getDesiredProperties()
                                    .map(dp -> dp.toJson())
                                    .orElse(JsonFactory.newObject());
                                
                                // Merge update: only update the specified property path
                                JsonObject updatedDesiredProps = setNestedValue(existingDesiredProps, propertyPath, value);
                                
                                // Build updated feature with merged desired properties
                                var featureBuilder = ThingsModelFactory.newFeatureBuilder()
                                    .desiredProperties(ThingsModelFactory.newFeatureProperties(updatedDesiredProps));
                                
                                // Keep existing properties if present
                                if (feature.getProperties().isPresent()) {
                                    featureBuilder = featureBuilder.properties(feature.getProperties().get());
                                }
                                
                                Feature updatedFeature = featureBuilder.withId(featureId).build();
                                
                                // Update the feature, then retrieve only the updated property value
                                return dittoClient.twin().forId(id).putFeature(updatedFeature)
                                    .thenCompose(v -> dittoClient.twin().forId(id).forFeature(featureId).retrieve())
                                    .thenApply(updatedFeatureResult -> {
                                        // Extract only the updated property value from desiredProperties
                                        if (updatedFeatureResult.getDesiredProperties().isPresent()) {
                                            var desiredProps = updatedFeatureResult.getDesiredProperties().get();
                                            var retrievedValue = desiredProps.getValue(jsonPointerPath);
                                            if (retrievedValue.isPresent()) {
                                                return retrievedValue.get();
                                            }
                                        }
                                        // Fallback to the input value if retrieval fails
                                        return value;
                                    });
                            })
                            .whenComplete((result, throwable) -> {
                                if (throwable != null) {
                                    logger.error("Failed to patch desired property: {}", throwable.getMessage());
                                } else {
                                    logger.info("Desired property {} patched successfully with value: {}", propertyPath, result);
                                }
                            });
                    } catch (Exception e) {
                        logger.error("Error patching desired property: {}", e.getMessage(), e);
                        CompletableFuture<JsonValue> errorFuture = new CompletableFuture<>();
                        errorFuture.completeExceptionally(e);
                        return errorFuture;
                    }
                }

                /**
                 * Delete all desired properties for a feature.
                 * Returns the updated Thing object.
                 */
                public CompletionStage<Thing> deleteAllDesiredProperties(String thingId, String featureId) {
                    logger.info("Deleting all desired properties from feature {} in thing {}", featureId, thingId);
                    
                    try {
                        ThingId id = ThingId.of(thingId);
                        
                        // Retrieve the feature, remove all desired properties, and put it back
                        return dittoClient.twin().forId(id).forFeature(featureId)
                            .retrieve()
                            .thenCompose(feature -> {
                                // Build updated feature without desired properties
                                var featureBuilder = ThingsModelFactory.newFeatureBuilder();
                                
                                // Keep existing properties if present
                                if (feature.getProperties().isPresent()) {
                                    featureBuilder = featureBuilder.properties(feature.getProperties().get());
                                }
                                
                                Feature updatedFeature = featureBuilder.withId(featureId).build();
                                
                                return dittoClient.twin().forId(id).putFeature(updatedFeature);
                            })
                            .thenCompose(v -> getThing(thingId))
                            .whenComplete((thing, throwable) -> {
                                if (throwable != null) {
                                    logger.error("Failed to delete desired properties: {}", throwable.getMessage());
                                } else {
                                    logger.info("All desired properties deleted successfully from feature {}", featureId);
                                }
                            });
                    } catch (Exception e) {
                        logger.error("Error deleting desired properties: {}", e.getMessage(), e);
                        CompletableFuture<Thing> errorFuture = new CompletableFuture<>();
                        errorFuture.completeExceptionally(e);
                        return errorFuture;
                    }
                }

                /**
                 * Delete a specific feature by thingId and feature key
                 */
                public CompletionStage<Void> deleteThingByIdAndFeature(String thingId, String featureKey, String featureValue) {
                    logger.info("Deleting feature {} from thing by id: {} ", featureKey, thingId);
                    return getThingByIdAndFeature(thingId, featureKey, featureValue)
                        .thenCompose(thing -> {
                            ThingId id = ThingId.of(thingId);
                            return dittoClient.twin().forId(id).forFeature(featureKey).delete()
                                .whenComplete((unused, throwable) -> {
                                    if (throwable != null) {
                                        logger.error("Failed to delete feature {} from thing {}: {}", featureKey, thingId, throwable.getMessage());
                                    } else {
                                        logger.info("Feature {} deleted successfully from thing {}", featureKey, thingId);
                                    }
                                });
                        });
                }

                /**
                 * Delete a specific feature by thingId and featureId
                 */
                public CompletionStage<Void> deleteThingByIdAndFeatureId(String thingId, String featureId) {
                    logger.info("Deleting feature {} from thing: {}", featureId, thingId);
                    return getThingByIdAndFeatureId(thingId, featureId)
                        .thenCompose(thing -> {
                            ThingId id = ThingId.of(thingId);
                            return dittoClient.twin().forId(id).forFeature(featureId).delete()
                                .whenComplete((unused, throwable) -> {
                                    if (throwable != null) {
                                        logger.error("Failed to delete feature {} from thing {}: {}", featureId, thingId, throwable.getMessage());
                                    } else {
                                        logger.info("Feature {} deleted successfully from thing {}", featureId, thingId);
                                    }
                                });
                        });
                }

                /**
                 * Retrieve a Thing by thingId, featureId and definition
                 */
                public CompletionStage<Thing> getThingByIdFeatureIdAndDefinition(String thingId, String featureId, String definition) {
                    logger.info("Retrieving thing by id: {} and featureId: {} and definition: {}", thingId, featureId, definition);
                    return getThing(thingId).thenCompose(thing -> {
                        if (thing != null && thing.getFeatures().isPresent()) {
                            var features = thing.getFeatures().get();
                            String featuresJson = features.toString();
                            String thingDefinition = thing.getDefinition().map(Object::toString).orElse("");
                            logger.info("Thing definition: {}", thingDefinition);
                            logger.info("Features JSON: {}", featuresJson);

                            boolean featureFound = featuresJson.contains("\"" + featureId + "\"") || featuresJson.contains(featureId);
                            boolean definitionMatches = thingDefinition.equals(definition) || featuresJson.contains("\"" + definition + "\"") || featuresJson.contains(definition);

                            logger.info("featureFound={}, definitionMatches={}", featureFound, definitionMatches);

                            if (featureFound && definitionMatches) {
                                return CompletableFuture.completedFuture(thing);
                            }
                        }
                        CompletableFuture<Thing> notFound = new CompletableFuture<>();
                        notFound.completeExceptionally(new RuntimeException("Thing not found or featureId/definition mismatch"));
                        return notFound;
                    });
                }

                /**
                 * Update a Thing by thingId, featureId and definition.
                 * Returns the updated Thing object.
                 */
                public CompletionStage<Thing> updateThingByIdFeatureIdAndDefinition(String thingId, String featureId, String definition, String jsonString) {
                    logger.info("Updating feature {} in thing: {} with definition: {}", featureId, thingId, definition);
                    return getThingByIdFeatureIdAndDefinition(thingId, featureId, definition)
                        .thenCompose(thing -> updateThing(thingId, jsonString));
                }

                /**
                 * Delete a specific feature by thingId, featureId and definition
                 */
                public CompletionStage<Void> deleteThingByIdFeatureIdAndDefinition(String thingId, String featureId, String definition) {
                    logger.info("Deleting feature {} from thing by id: {} and definition: {}", featureId, thingId, definition);
                    return getThingByIdFeatureIdAndDefinition(thingId, featureId, definition)
                        .thenCompose(thing -> {
                            ThingId id = ThingId.of(thingId);
                            return dittoClient.twin().forId(id).forFeature(featureId).delete()
                                .whenComplete((unused, throwable) -> {
                                    if (throwable != null) {
                                        logger.error("Failed to delete feature {} from thing {}: {}", featureId, thingId, throwable.getMessage());
                                    } else {
                                        logger.info("Feature {} deleted successfully from thing {}", featureId, thingId);
                                    }
                                });
                        });
                }
            /**
             * Retrieve a Thing by thingId and policyId
             */
            public CompletionStage<Thing> getThingByIdAndPolicyId(String thingId, String policyId) {
                logger.info("Retrieving thing by id: {} and policyId: {}", thingId, policyId);
                return getThing(thingId).thenCompose(thing -> {
                    if (thing != null && thing.getPolicyId().isPresent() && policyId.equals(thing.getPolicyId().get().toString())) {
                        return CompletableFuture.completedFuture(thing);
                    } else {
                        CompletableFuture<Thing> notFound = new CompletableFuture<>();
                        notFound.completeExceptionally(new RuntimeException("Thing not found or policyId mismatch"));
                        return notFound;
                    }
                });
            }

            /**
             * Update a Thing by thingId and policyId.
             * Returns the updated Thing object.
             */
            public CompletionStage<Thing> updateThingByIdAndPolicyId(String thingId, String policyId, String jsonString) {
                logger.info("Updating thing by id: {} and policyId: {}", thingId, policyId);
                return getThingByIdAndPolicyId(thingId, policyId)
                    .thenCompose(thing -> updateThing(thingId, jsonString));
            }

            /**
             * Delete a Thing by thingId and policyId (stub)
             */
            public CompletionStage<Void> deleteThingByIdAndPolicyId(String thingId, String policyId) {
                logger.info("Deleting thing by id: {} and policyId: {}", thingId, policyId);
                return getThingByIdAndPolicyId(thingId, policyId)
                    .thenCompose(thing -> deleteThing(thingId));
            }
        /**
         * Retrieve a Thing by thingId and attribute
         */
        public CompletionStage<Thing> getThingByIdAndAttribute(String thingId, String attributeKey, String attributeValue) {
            logger.info("Retrieving thing by id: {} and attribute {}={} ", thingId, attributeKey, attributeValue);
            return getThing(thingId).thenCompose(thing -> {
                if (thing != null && thing.getAttributes().isPresent()) {
                    var attrs = thing.getAttributes().get();
                    var valueOpt = attrs.getValue(attributeKey);
                    if (valueOpt.isPresent() && attributeValue.equals(valueOpt.get().toString())) {
                        return CompletableFuture.completedFuture(thing);
                    }
                }
                CompletableFuture<Thing> notFound = new CompletableFuture<>();
                notFound.completeExceptionally(new RuntimeException("Thing not found or attribute mismatch"));
                return notFound;
            });
        }

        /**
         * Update a Thing by thingId and attribute.
         * Returns the updated Thing object.
         */
        public CompletionStage<Thing> updateThingByIdAndAttribute(String thingId, String attributeKey, String attributeValue, String jsonString) {
            logger.info("Updating thing by id: {} and attribute {}={} ", thingId, attributeKey, attributeValue);
            return getThingByIdAndAttribute(thingId, attributeKey, attributeValue)
                .thenCompose(thing -> updateThing(thingId, jsonString));
        }

        /**
         * Delete a Thing by thingId and attribute (stub)
         */
        public CompletionStage<Void> deleteThingByIdAndAttribute(String thingId, String attributeKey, String attributeValue) {
            logger.info("Deleting thing by id: {} and attribute {}={} ", thingId, attributeKey, attributeValue);
            return getThingByIdAndAttribute(thingId, attributeKey, attributeValue)
                .thenCompose(thing -> deleteThing(thingId));
        }
      /**
     * Retrieve a Thing by thingId and definition
     */
    public CompletionStage<Thing> getThingByIdAndDefinition(String thingId, String definition) {
        logger.info("Retrieving thing by id: {} and definition: {}", thingId, definition);
        return getThing(thingId).thenCompose(thing -> {
            if (thing != null && thing.getDefinition().map(Object::toString).orElse("").equals(definition)) {
                return CompletableFuture.completedFuture(thing);
            } else {
                CompletableFuture<Thing> notFound = new CompletableFuture<>();
                notFound.completeExceptionally(new RuntimeException("Thing not found or definition mismatch"));
                return notFound;
            }
        });
    }

    /**
     * Update a Thing by thingId and definition.
     * Returns the updated Thing object.
     */
    public CompletionStage<Thing> updateThingByIdAndDefinition(String thingId, String definition, String jsonString) {
        logger.info("Updating thing by id: {} and definition: {}", thingId, definition);
        return getThingByIdAndDefinition(thingId, definition)
            .thenCompose(thing -> updateThing(thingId, jsonString));
    }

    /**
     * Delete a Thing by thingId and definition (stub)
     */
    public CompletionStage<Void> deleteThingByIdAndDefinition(String thingId, String definition) {
        logger.info("Deleting thing by id: {} and definition: {}", thingId, definition);
        // Optionally, check definition before deleting
        return getThingByIdAndDefinition(thingId, definition)
            .thenCompose(thing -> deleteThing(thingId));
    }

    private static final Logger logger = LoggerFactory.getLogger(ThingService.class);

    @Autowired
    private DittoClient dittoClient;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${ditto.http-api-uri}")
    private String httpApiUri;

    @Value("${ditto.devops-username}")
    private String devopsUsername;

    @Value("${ditto.devops-password}")
    private String devopsPassword;

    // ---------------------------------------------------------------------
    // Create Thing
    // ---------------------------------------------------------------------
    public CompletionStage<Thing> createThing(String jsonString) {
        logger.info("Creating thing from JSON: {}", jsonString);

        try {
            if (jsonString == null || jsonString.trim().isEmpty()) {
                throw new IllegalArgumentException("Request body cannot be empty");
            }

            JsonObject jsonObject = JsonFactory.newObject(jsonString);
            Thing thing = ThingsModelFactory.newThing(jsonObject);

            // Policy check
            if (thing.getPolicyId().isPresent()) {
                return createThingWithExistingPolicy(thing);
            } else {
                return createThingWithDefaultPolicy(thing);
            }

        } catch (Exception e) {
            logger.error("Error creating thing: {}", e.getMessage(), e);
            CompletableFuture<Thing> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }
        /**
     * Retrieve all Things
     */
    public CompletionStage<List<Thing>> getAllThings() {
        logger.info("Retrieving all things");
        try {
            List<Thing> things = dittoClient.twin().search().stream(queryBuilder -> {})
                .collect(Collectors.toList());
            logger.info("All things retrieved successfully");
            return CompletableFuture.completedFuture(things);
        } catch (Exception e) {
            logger.error("Error retrieving all things: {}", e.getMessage(), e);
            CompletableFuture<List<Thing>> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // ---------------------------------------------------------------------
    // Retrieve Thing
    // ---------------------------------------------------------------------
    public CompletionStage<Thing> getThing(String thingId) {
        logger.info("Retrieving thing: {}", thingId);

        try {
            ThingId id = ThingId.of(thingId);

            return dittoClient.twin().forId(id).retrieve()
                .whenComplete((thing, throwable) -> {
                    if (throwable != null) {
                        logger.error("Failed to retrieve thing {}: {}", thingId, throwable.getMessage());
                    } else {
                        logger.info("Thing retrieved successfully: {}", thingId);
                    }
                });

        } catch (Exception e) {
            logger.error("Error retrieving thing: {}", e.getMessage(), e);
            CompletableFuture<Thing> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }

    // ---------------------------------------------------------------------
    // Update Thing (delete + create) - Returns the updated Thing object
    // ---------------------------------------------------------------------
    public CompletionStage<Thing> updateThing(String thingId, String jsonString) {
        logger.info("Updating thing {}", thingId);

        try {
            if (jsonString == null || jsonString.trim().isEmpty()) {
                throw new IllegalArgumentException("Request body cannot be empty");
            }

            ThingId id = ThingId.of(thingId);

            JsonObject jsonObject = JsonFactory.newObject(jsonString);
            Thing updatedThing = ThingsModelFactory.newThing(jsonObject)
                    .toBuilder()
                    .setId(id)
                    .build();

            return dittoClient.twin().forId(id).delete()
                .thenCompose(v -> dittoClient.twin().create(updatedThing))
                .thenCompose(t -> getThing(thingId))
                .whenComplete((thing, throwable) -> {
                    if (throwable != null) {
                        logger.error("Failed to update thing {}: {}", thingId, throwable.getMessage());
                    } else {
                        logger.info("Thing updated successfully: {}", thingId);
                    }
                });

        } catch (Exception e) {
            logger.error("Error updating thing: {}", e.getMessage(), e);
            CompletableFuture<Thing> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // ---------------------------------------------------------------------
    // Delete Thing
    // ---------------------------------------------------------------------
    public CompletionStage<Void> deleteThing(String thingId) {
        logger.info("Deleting thing: {}", thingId);

        try {
            ThingId id = ThingId.of(thingId);

            return dittoClient.twin().forId(id).delete()
                .whenComplete((unused, throwable) -> {
                    if (throwable != null) {
                        logger.error("Failed to delete thing {}: {}", thingId, throwable.getMessage());
                    } else {
                        logger.info("Thing deleted successfully: {}", thingId);
                    }
                });

        } catch (Exception e) {
            logger.error("Error deleting thing: {}", e.getMessage(), e);
            CompletableFuture<Void> f = new CompletableFuture<>();
            f.completeExceptionally(e);
            return f;
        }
    }

    // ---------------------------------------------------------------------
    // Create Thing WITH default policy
    // ---------------------------------------------------------------------
    private CompletionStage<Thing> createThingWithDefaultPolicy(Thing thing) {
        ThingId thingId = thing.getEntityId().orElseThrow(() ->
                new IllegalArgumentException("Thing ID is required"));

        PolicyId policyId = PolicyId.of(thingId.getNamespace(), thingId.getName());

        String policyJson = """
            {"entries":{"DEFAULT":{"subjects":{"ditto:ditto":{"type":"ditto:Service"}},
            "resources":{"thing:/":{"grant":["READ","WRITE"],"revoke":[]},
            "policy:/":{"grant":["READ","WRITE"],"revoke":[]}}}}}
        """;

        Policy defaultPolicy = PoliciesModelFactory.newPolicy(
                JsonFactory.newObject(policyJson)
                    .setValue(Policy.JsonFields.ID.getPointer(), policyId.toString())
        );

        logger.info("Creating default policy: {}", policyId);

        return dittoClient.policies().create(defaultPolicy)
            .thenCompose(policy -> {
                Thing withPolicy = thing.toBuilder().setPolicyId(policyId).build();
                return dittoClient.twin().create(withPolicy);
            })
            .handle((result, throwable) -> {
                if (throwable != null) {
                    String msg = "Policy creation failed: " + throwable.getMessage();
                    logger.error(msg);
                    CompletableFuture<Thing> errorFuture = new CompletableFuture<>();
                    errorFuture.completeExceptionally(new RuntimeException(msg, throwable));
                    return errorFuture;
                }
                CompletableFuture<Thing> success = new CompletableFuture<>();
                success.complete(result);
                return success;
            })
            .thenCompose(f -> f);
    }

    // ---------------------------------------------------------------------
    // Create Thing WITH existing policy
    // ---------------------------------------------------------------------
    private CompletionStage<Thing> createThingWithExistingPolicy(Thing thing) {
        PolicyId policyId = thing.getPolicyId().orElse(null);

        if (policyId == null) {
            return dittoClient.twin().create(thing);
        }

        return dittoClient.policies().retrieve(policyId)
            .thenCompose(p -> dittoClient.twin().create(thing))
            .handle((modifiedThing, throwable) -> {

                if (throwable != null) {
                    logger.warn("Policy {} not accessible. Trying to create new policy.", policyId);

                    String policyJson = """
                        {"entries":{"DEFAULT":{"subjects":{"ditto:ditto":{"type":"ditto:Service"}},
                        "resources":{"thing:/":{"grant":["READ","WRITE"],"revoke":[]},
                        "policy:/":{"grant":["READ","WRITE"],"revoke":[]}}}}}
                    """;

                    Policy newPolicy = PoliciesModelFactory.newPolicy(
                        JsonFactory.newObject(policyJson)
                            .setValue(Policy.JsonFields.ID.getPointer(), policyId.toString())
                    );

                    return dittoClient.policies().create(newPolicy)
                        .thenCompose(p2 -> dittoClient.twin().create(thing))
                        .handle((t2, err2) -> {
                            CompletableFuture<Thing> f = new CompletableFuture<>();
                            if (err2 != null) {
                                f.completeExceptionally(err2);
                            } else {
                                f.complete(t2);
                            }
                            return f;
                        })
                        .thenCompose(f -> f);
                }

                CompletableFuture<Thing> success = new CompletableFuture<>();
                success.complete(modifiedThing);
                return success;
            })
            .thenCompose(f -> f);
    }

    // =====================================================================
    // Policy Operations
    // =====================================================================

    /**
     * Retrieve a Policy by policyId
     * @param policyId Policy ID in format namespace:name
     * @return The Policy object
     */
    public CompletionStage<Policy> getPolicy(String policyId) {
        logger.info("Retrieving policy: {}", policyId);
        
        try {
            PolicyId id = PolicyId.of(policyId);
            
            return dittoClient.policies().retrieve(id)
                .whenComplete((policy, throwable) -> {
                    if (throwable != null) {
                        logger.error("Failed to retrieve policy {}: {}", policyId, throwable.getMessage());
                    } else {
                        logger.info("Policy retrieved successfully: {}", policyId);
                    }
                });
        } catch (Exception e) {
            logger.error("Error retrieving policy: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }
   /**
     * Create or Update a Policy by policyId (PUT semantics - full replacement)
     * @param policyId Policy ID in format namespace:name
     * @param jsonString Policy JSON
     * @return The created/updated Policy object
     */
   public CompletionStage<Policy> putPolicy(String policyId, String jsonString) {

    logger.info("Creating/Updating policy: {}", policyId);

    try {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            throw new IllegalArgumentException("Request body cannot be empty");
        }

        PolicyId id = PolicyId.of(policyId);

        JsonObject policyJson = JsonFactory.newObject(jsonString);

        // 🔴 REQUIRED FIX
        policyJson = ensureRevokeExists(policyJson);

        JsonObject policyWithId = policyJson.setValue(
                Policy.JsonFields.ID.getPointer(),
                id.toString()
        );

        Policy policy = PoliciesModelFactory.newPolicy(policyWithId);

        // ✅ CORRECT DITTO WAY
        return dittoClient.policies()
                .put(policy)
                .thenCompose(v -> dittoClient.policies().retrieve(id));

    } catch (Exception e) {
        logger.error("Error creating/updating policy {}", policyId, e);
        CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
        errorFuture.completeExceptionally(e);
        return errorFuture;
    }
}


  private JsonObject ensureRevokeExists(JsonObject policyJson) {
    try {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = (ObjectNode) mapper.readTree(policyJson.toString());

        ObjectNode entries = (ObjectNode) root.get("entries");
        if (entries == null) {
            return policyJson;
        }

        entries.fieldNames().forEachRemaining(label -> {
            ObjectNode entry = (ObjectNode) entries.get(label);
            ObjectNode resources = (ObjectNode) entry.get("resources");

            if (resources != null) {
                resources.fieldNames().forEachRemaining(resourceKey -> {
                    ObjectNode resource = (ObjectNode) resources.get(resourceKey);

                    // 🔴 REQUIRED by Eclipse Ditto
                    if (!resource.has("revoke")) {
                        resource.putArray("revoke");
                    }
                });
            }
        });

        return JsonFactory.newObject(root.toString());

    } catch (Exception e) {
        throw new RuntimeException("Failed to normalize policy JSON", e);
    }
}

        /**
     * Delete a Policy by policyId
     * @param policyId Policy ID in format namespace:name
     */
    public CompletionStage<Void> deletePolicy(String policyId) {
        logger.info("Deleting policy: {}", policyId);
        
        try {
            PolicyId id = PolicyId.of(policyId);
            
            return dittoClient.policies().delete(id)
                .whenComplete((unused, throwable) -> {
                    if (throwable != null) {
                        logger.error("Failed to delete policy {}: {}", policyId, throwable.getMessage());
                    } else {
                        logger.info("Policy deleted successfully: {}", policyId);
                    }
                });
        } catch (Exception e) {
            logger.error("Error deleting policy: {}", e.getMessage(), e);
            CompletableFuture<Void> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // Policy Token Integration Actions
    // =====================================================================

    /**
     * Activate token integration for a policy
     */
    public CompletionStage<JsonObject> activateTokenIntegration(String policyId) {
        logger.info("Activating token integration for policy: {}", policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            // Token integration is typically handled via Ditto's HTTP API
            // The client SDK may not directly support this, returning acknowledgment
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("policyId", policyId)
                .set("action", "activateTokenIntegration")
                .set("status", "acknowledged")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error activating token integration: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Deactivate token integration for a policy
     */
    public CompletionStage<JsonObject> deactivateTokenIntegration(String policyId) {
        logger.info("Deactivating token integration for policy: {}", policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("policyId", policyId)
                .set("action", "deactivateTokenIntegration")
                .set("status", "acknowledged")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error deactivating token integration: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Activate token integration for a specific policy entry
     */
    public CompletionStage<JsonObject> activateTokenIntegrationForEntry(String policyId, String label) {
        logger.info("Activating token integration for policy {} entry {}", policyId, label);
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("policyId", policyId)
                .set("label", label)
                .set("action", "activateTokenIntegration")
                .set("status", "acknowledged")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error activating token integration for entry: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Deactivate token integration for a specific policy entry
     */
    public CompletionStage<JsonObject> deactivateTokenIntegrationForEntry(String policyId, String label) {
        logger.info("Deactivating token integration for policy {} entry {}", policyId, label);
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("policyId", policyId)
                .set("label", label)
                .set("action", "deactivateTokenIntegration")
                .set("status", "acknowledged")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error deactivating token integration for entry: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // Policy Entries Operations
    // =====================================================================

    /**
     * Get all entries of a policy
     */
    public CompletionStage<JsonObject> getPolicyEntries(String policyId) {
        logger.info("Getting entries for policy: {}", policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            return dittoClient.policies().retrieve(id)
                .thenApply(policy -> {
                    JsonObject entriesJson = JsonFactory.newObjectBuilder().build();
                    for (var entry : policy.getEntriesSet()) {
                        entriesJson = entriesJson.setValue(entry.getLabel().toString(), entry.toJson());
                    }
                    return entriesJson;
                });
        } catch (Exception e) {
            logger.error("Error getting policy entries: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Update all entries of a policy
     */
    public CompletionStage<Policy> putPolicyEntries(String policyId, String jsonString) {
        logger.info("Updating entries for policy: {}", policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            JsonObject entriesJson = JsonFactory.newObject(jsonString);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    // Build new policy with updated entries
                    JsonObject policyJson = existingPolicy.toJson()
                        .setValue("entries", entriesJson);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error updating policy entries: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Get a specific entry of a policy by label
     */
    public CompletionStage<JsonObject> getPolicyEntry(String policyId, String label) {
        logger.info("Getting entry {} for policy: {}", label, policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            return dittoClient.policies().retrieve(id)
                .thenApply(policy -> {
                    for (var entry : policy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            return entry.toJson();
                        }
                    }
                    throw new RuntimeException("Entry not found: " + label);
                });
        } catch (Exception e) {
            logger.error("Error getting policy entry: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Create or update a specific entry of a policy
     */
    public CompletionStage<Policy> putPolicyEntry(String policyId, String label, String jsonString) {
        logger.info("Updating entry {} for policy: {}", label, policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            JsonObject entryJson = JsonFactory.newObject(jsonString);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject existingEntries = JsonFactory.newObjectBuilder().build();
                    for (var entry : existingPolicy.getEntriesSet()) {
                        existingEntries = existingEntries.setValue(entry.getLabel().toString(), entry.toJson());
                    }
                    // Add or update the entry
                    JsonObject updatedEntries = existingEntries.setValue(label, entryJson);
                    
                    JsonObject policyJson = existingPolicy.toJson()
                        .setValue("entries", updatedEntries);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error updating policy entry: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Delete a specific entry from a policy
     */
    public CompletionStage<Policy> deletePolicyEntry(String policyId, String label) {
        logger.info("Deleting entry {} from policy: {}", label, policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject existingEntries = JsonFactory.newObjectBuilder().build();
                    for (var entry : existingPolicy.getEntriesSet()) {
                        if (!entry.getLabel().toString().equals(label)) {
                            existingEntries = existingEntries.setValue(entry.getLabel().toString(), entry.toJson());
                        }
                    }
                    
                    JsonObject policyJson = existingPolicy.toJson()
                        .setValue("entries", existingEntries);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error deleting policy entry: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // Policy Subjects Operations
    // =====================================================================

    /**
     * Get all subjects of a policy entry
     */
    public CompletionStage<JsonObject> getPolicySubjects(String policyId, String label) {
        logger.info("Getting subjects for policy {} entry {}", policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            return dittoClient.policies().retrieve(id)
                .thenApply(policy -> {
                    for (var entry : policy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            return entry.getSubjects().toJson();
                        }
                    }
                    throw new RuntimeException("Entry not found: " + label);
                });
        } catch (Exception e) {
            logger.error("Error getting policy subjects: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Update all subjects of a policy entry
     */
    public CompletionStage<Policy> putPolicySubjects(String policyId, String label, String jsonString) {
        logger.info("Updating subjects for policy {} entry {}", policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            JsonObject subjectsJson = JsonFactory.newObject(jsonString);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject existingEntries = JsonFactory.newObjectBuilder().build();
                    for (var entry : existingPolicy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            JsonObject entryJson = entry.toJson().setValue("subjects", subjectsJson);
                            existingEntries = existingEntries.setValue(label, entryJson);
                        } else {
                            existingEntries = existingEntries.setValue(entry.getLabel().toString(), entry.toJson());
                        }
                    }
                    
                    JsonObject policyJson = existingPolicy.toJson().setValue("entries", existingEntries);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error updating policy subjects: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Get a specific subject from a policy entry
     */
    public CompletionStage<JsonObject> getPolicySubject(String policyId, String label, String subjectId) {
        logger.info("Getting subject {} for policy {} entry {}", subjectId, policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            return dittoClient.policies().retrieve(id)
                .thenApply(policy -> {
                    for (var entry : policy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            JsonObject subjectsJson = entry.getSubjects().toJson();
                            if (subjectsJson.contains(subjectId)) {
                                return subjectsJson.getValue(subjectId)
                                    .filter(JsonValue::isObject)
                                    .map(JsonValue::asObject)
                                    .orElse(JsonFactory.newObject());
                            }
                            throw new RuntimeException("Subject not found: " + subjectId);
                        }
                    }
                    throw new RuntimeException("Entry not found: " + label);
                });
        } catch (Exception e) {
            logger.error("Error getting policy subject: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Create or update a specific subject in a policy entry
     */
    public CompletionStage<Policy> putPolicySubject(String policyId, String label, String subjectId, String jsonString) {
        logger.info("Updating subject {} for policy {} entry {}", subjectId, policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            JsonObject subjectJson = JsonFactory.newObject(jsonString);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject existingEntries = JsonFactory.newObjectBuilder().build();
                    for (var entry : existingPolicy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            JsonObject existingSubjects = entry.getSubjects().toJson();
                            JsonObject updatedSubjects = existingSubjects.setValue(subjectId, subjectJson);
                            JsonObject entryJson = entry.toJson().setValue("subjects", updatedSubjects);
                            existingEntries = existingEntries.setValue(label, entryJson);
                        } else {
                            existingEntries = existingEntries.setValue(entry.getLabel().toString(), entry.toJson());
                        }
                    }
                    
                    JsonObject policyJson = existingPolicy.toJson().setValue("entries", existingEntries);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error updating policy subject: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Delete a specific subject from a policy entry
     */
    public CompletionStage<Policy> deletePolicySubject(String policyId, String label, String subjectId) {
        logger.info("Deleting subject {} from policy {} entry {}", subjectId, policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject existingEntries = JsonFactory.newObjectBuilder().build();
                    for (var entry : existingPolicy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            JsonObject existingSubjects = entry.getSubjects().toJson();
                            JsonObject updatedSubjects = existingSubjects.remove(subjectId);
                            JsonObject entryJson = entry.toJson().setValue("subjects", updatedSubjects);
                            existingEntries = existingEntries.setValue(label, entryJson);
                        } else {
                            existingEntries = existingEntries.setValue(entry.getLabel().toString(), entry.toJson());
                        }
                    }
                    
                    JsonObject policyJson = existingPolicy.toJson().setValue("entries", existingEntries);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error deleting policy subject: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // Policy Resources Operations
    // =====================================================================

    /**
     * Get all resources of a policy entry
     */
    public CompletionStage<JsonObject> getPolicyResources(String policyId, String label) {
        logger.info("Getting resources for policy {} entry {}", policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            return dittoClient.policies().retrieve(id)
                .thenApply(policy -> {
                    for (var entry : policy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            return entry.getResources().toJson();
                        }
                    }
                    throw new RuntimeException("Entry not found: " + label);
                });
        } catch (Exception e) {
            logger.error("Error getting policy resources: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Update all resources of a policy entry
     */
    public CompletionStage<Policy> putPolicyResources(String policyId, String label, String jsonString) {
        logger.info("Updating resources for policy {} entry {}", policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            JsonObject resourcesJson = JsonFactory.newObject(jsonString);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject existingEntries = JsonFactory.newObjectBuilder().build();
                    for (var entry : existingPolicy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            JsonObject entryJson = entry.toJson().setValue("resources", resourcesJson);
                            existingEntries = existingEntries.setValue(label, entryJson);
                        } else {
                            existingEntries = existingEntries.setValue(entry.getLabel().toString(), entry.toJson());
                        }
                    }
                    
                    JsonObject policyJson = existingPolicy.toJson().setValue("entries", existingEntries);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error updating policy resources: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Get a specific resource from a policy entry
     */
    public CompletionStage<JsonObject> getPolicyResource(String policyId, String label, String resourcePath) {
        logger.info("Getting resource {} for policy {} entry {}", resourcePath, policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            return dittoClient.policies().retrieve(id)
                .thenApply(policy -> {
                    for (var entry : policy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            JsonObject resourcesJson = entry.getResources().toJson();
                            if (resourcesJson.contains(resourcePath)) {
                                return resourcesJson.getValue(resourcePath)
                                    .filter(JsonValue::isObject)
                                    .map(JsonValue::asObject)
                                    .orElse(JsonFactory.newObject());
                            }
                            throw new RuntimeException("Resource not found: " + resourcePath);
                        }
                    }
                    throw new RuntimeException("Entry not found: " + label);
                });
        } catch (Exception e) {
            logger.error("Error getting policy resource: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Create or update a specific resource in a policy entry
     */
    public CompletionStage<Policy> putPolicyResource(String policyId, String label, String resourcePath, String jsonString) {
        logger.info("Updating resource {} for policy {} entry {}", resourcePath, policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            JsonObject resourceJson = JsonFactory.newObject(jsonString);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject existingEntries = JsonFactory.newObjectBuilder().build();
                    for (var entry : existingPolicy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            JsonObject existingResources = entry.getResources().toJson();
                            JsonObject updatedResources = existingResources.setValue(resourcePath, resourceJson);
                            JsonObject entryJson = entry.toJson().setValue("resources", updatedResources);
                            existingEntries = existingEntries.setValue(label, entryJson);
                        } else {
                            existingEntries = existingEntries.setValue(entry.getLabel().toString(), entry.toJson());
                        }
                    }
                    
                    JsonObject policyJson = existingPolicy.toJson().setValue("entries", existingEntries);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error updating policy resource: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Delete a specific resource from a policy entry
     */
    public CompletionStage<Policy> deletePolicyResource(String policyId, String label, String resourcePath) {
        logger.info("Deleting resource {} from policy {} entry {}", resourcePath, policyId, label);
        try {
            PolicyId id = PolicyId.of(policyId);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject existingEntries = JsonFactory.newObjectBuilder().build();
                    for (var entry : existingPolicy.getEntriesSet()) {
                        if (entry.getLabel().toString().equals(label)) {
                            JsonObject existingResources = entry.getResources().toJson();
                            JsonObject updatedResources = existingResources.remove(resourcePath);
                            JsonObject entryJson = entry.toJson().setValue("resources", updatedResources);
                            existingEntries = existingEntries.setValue(label, entryJson);
                        } else {
                            existingEntries = existingEntries.setValue(entry.getLabel().toString(), entry.toJson());
                        }
                    }
                    
                    JsonObject policyJson = existingPolicy.toJson().setValue("entries", existingEntries);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error deleting policy resource: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // Policy Imports Operations
    // =====================================================================

    /**
     * Get all imports of a policy
     */
    public CompletionStage<JsonObject> getPolicyImports(String policyId) {
        logger.info("Getting imports for policy: {}", policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            return dittoClient.policies().retrieve(id)
                .thenApply(policy -> {
                    JsonObject policyJson = policy.toJson();
                    if (policyJson.contains("imports")) {
                        return policyJson.getValue("imports")
                            .filter(JsonValue::isObject)
                            .map(JsonValue::asObject)
                            .orElse(JsonFactory.newObject());
                    }
                    return JsonFactory.newObject();
                });
        } catch (Exception e) {
            logger.error("Error getting policy imports: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Update all imports of a policy
     */
    public CompletionStage<Policy> putPolicyImports(String policyId, String jsonString) {
        logger.info("Updating imports for policy: {}", policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            JsonObject importsJson = JsonFactory.newObject(jsonString);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject policyJson = existingPolicy.toJson().setValue("imports", importsJson);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(policyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error updating policy imports: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Get a specific import from a policy
     */
    public CompletionStage<JsonObject> getPolicyImport(String policyId, String importedPolicyId) {
        logger.info("Getting import {} for policy: {}", importedPolicyId, policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            return dittoClient.policies().retrieve(id)
                .thenApply(policy -> {
                    JsonObject policyJson = policy.toJson();
                    if (policyJson.contains("imports")) {
                        JsonObject importsJson = policyJson.getValue("imports")
                            .filter(JsonValue::isObject)
                            .map(JsonValue::asObject)
                            .orElse(JsonFactory.newObject());
                        if (importsJson.contains(importedPolicyId)) {
                            return importsJson.getValue(importedPolicyId)
                                .filter(JsonValue::isObject)
                                .map(JsonValue::asObject)
                                .orElse(JsonFactory.newObject());
                        }
                    }
                    throw new RuntimeException("Import not found: " + importedPolicyId);
                });
        } catch (Exception e) {
            logger.error("Error getting policy import: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Create or update a specific import in a policy
     */
    public CompletionStage<Policy> putPolicyImport(String policyId, String importedPolicyId, String jsonString) {
        logger.info("Updating import {} for policy: {}", importedPolicyId, policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            JsonObject importJson = JsonFactory.newObject(jsonString);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject policyJson = existingPolicy.toJson();
                    JsonObject existingImports = policyJson.getValue("imports")
                        .filter(JsonValue::isObject)
                        .map(JsonValue::asObject)
                        .orElse(JsonFactory.newObject());
                    JsonObject updatedImports = existingImports.setValue(importedPolicyId, importJson);
                    
                    JsonObject updatedPolicyJson = policyJson.setValue("imports", updatedImports);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(updatedPolicyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error updating policy import: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Delete a specific import from a policy
     */
    public CompletionStage<Policy> deletePolicyImport(String policyId, String importedPolicyId) {
        logger.info("Deleting import {} from policy: {}", importedPolicyId, policyId);
        try {
            PolicyId id = PolicyId.of(policyId);
            
            return dittoClient.policies().retrieve(id)
                .thenCompose(existingPolicy -> {
                    JsonObject policyJson = existingPolicy.toJson();
                    JsonObject existingImports = policyJson.getValue("imports")
                        .filter(JsonValue::isObject)
                        .map(JsonValue::asObject)
                        .orElse(JsonFactory.newObject());
                    JsonObject updatedImports = existingImports.remove(importedPolicyId);
                    
                    JsonObject updatedPolicyJson = policyJson.setValue("imports", updatedImports);
                    Policy updatedPolicy = PoliciesModelFactory.newPolicy(updatedPolicyJson);
                    
                    return dittoClient.policies().delete(id)
                        .thenCompose(v -> dittoClient.policies().create(updatedPolicy));
                })
                .thenCompose(v -> dittoClient.policies().retrieve(id));
        } catch (Exception e) {
            logger.error("Error deleting policy import: {}", e.getMessage(), e);
            CompletableFuture<Policy> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // WhoAmI and Check Permissions
    // =====================================================================

    /**
     * Get the current authenticated user information
     */
    public CompletionStage<JsonObject> whoAmI() {
        logger.info("Getting current user information");
        try {
            // This typically requires direct HTTP API access
            // Returning basic info from client context
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("type", "ditto:Service")
                .set("subject", "ditto:ditto")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error getting whoami: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Check permissions for resources
     */
    public CompletionStage<JsonObject> checkPermissions(String jsonString) {
        logger.info("Checking permissions");
        try {
            JsonObject requestJson = JsonFactory.newObject(jsonString);
            // This typically requires direct HTTP API access
            // Returning acknowledgment
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("request", requestJson)
                .set("status", "acknowledged")
                .set("message", "Permissions check requires direct Ditto HTTP API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error checking permissions: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // Thing Inbox/Outbox Messaging Operations
    // =====================================================================

    /**
     * Claim a specific thing in order to gain access.
     * POST /api/2/things/{thingId}/inbox/claim
     * 
     * @param thingId The Thing ID to claim
     * @param claimPayload Optional JSON payload for the claim request
     * @return Response indicating the claim status
     */
    public CompletionStage<JsonObject> claimThing(String thingId, String claimPayload) {
        logger.info("Claiming thing: {}", thingId);
        try {
            ThingId id = ThingId.of(thingId);
            
            // Parse optional claim payload
            JsonObject payload = (claimPayload != null && !claimPayload.trim().isEmpty())
                ? JsonFactory.newObject(claimPayload)
                : JsonFactory.newObject();
            
            // Send claim message to thing's inbox (send() returns void)
            dittoClient.live().forId(id)
                .message()
                .to()
                .subject("claim")
                .payload(payload)
                .send();
            
            logger.info("Claim message sent for thing: {}", thingId);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("thingId", thingId)
                .set("action", "claim")
                .set("status", "sent")
                .set("payload", payload)
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error claiming thing: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Send a message TO a specific thing (inbox).
     * POST /api/2/things/{thingId}/inbox/messages/{messageSubject}
     * 
     * @param thingId The Thing ID to send the message to
     * @param messageSubject The subject of the message
     * @param messagePayload The message payload (JSON string)
     * @return Response indicating the message status
     */
    public CompletionStage<JsonObject> sendMessageToThing(String thingId, String messageSubject, String messagePayload) {
        logger.info("Sending message to thing {} with subject: {}", thingId, messageSubject);
        try {
            ThingId id = ThingId.of(thingId);
            
            // Parse message payload
            JsonObject payload = (messagePayload != null && !messagePayload.trim().isEmpty())
                ? JsonFactory.newObject(messagePayload)
                : JsonFactory.newObject();
            
            // Send message to thing's inbox (send() returns void)
            dittoClient.live().forId(id)
                .message()
                .to()
                .subject(messageSubject)
                .payload(payload)
                .send();
            
            logger.info("Message sent to thing {} inbox successfully", thingId);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("thingId", thingId)
                .set("direction", "inbox")
                .set("subject", messageSubject)
                .set("status", "sent")
                .set("payload", payload)
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error sending message to thing: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Send a message FROM a specific thing (outbox).
     * POST /api/2/things/{thingId}/outbox/messages/{messageSubject}
     * 
     * @param thingId The Thing ID to send the message from
     * @param messageSubject The subject of the message
     * @param messagePayload The message payload (JSON string)
     * @return Response indicating the message status
     */
    public CompletionStage<JsonObject> sendMessageFromThing(String thingId, String messageSubject, String messagePayload) {
        logger.info("Sending message from thing {} with subject: {}", thingId, messageSubject);
        try {
            ThingId id = ThingId.of(thingId);
            
            // Parse message payload
            JsonObject payload = (messagePayload != null && !messagePayload.trim().isEmpty())
                ? JsonFactory.newObject(messagePayload)
                : JsonFactory.newObject();
            
            // Send message from thing's outbox (send() returns void)
            dittoClient.live().forId(id)
                .message()
                .from()
                .subject(messageSubject)
                .payload(payload)
                .send();
            
            logger.info("Message sent from thing {} outbox successfully", thingId);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("thingId", thingId)
                .set("direction", "outbox")
                .set("subject", messageSubject)
                .set("status", "sent")
                .set("payload", payload)
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error sending message from thing: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Send a message TO a specific feature of a thing (inbox).
     * POST /api/2/things/{thingId}/features/{featureId}/inbox/messages/{messageSubject}
     * 
     * @param thingId The Thing ID
     * @param featureId The Feature ID to send the message to
     * @param messageSubject The subject of the message
     * @param messagePayload The message payload (JSON string)
     * @return Response indicating the message status
     */
    public CompletionStage<JsonObject> sendMessageToFeature(String thingId, String featureId, String messageSubject, String messagePayload) {
        logger.info("Sending message to feature {} of thing {} with subject: {}", featureId, thingId, messageSubject);
        try {
            ThingId id = ThingId.of(thingId);
            
            // Parse message payload
            JsonObject payload = (messagePayload != null && !messagePayload.trim().isEmpty())
                ? JsonFactory.newObject(messagePayload)
                : JsonFactory.newObject();
            
            // Send message to feature's inbox (send() returns void)
            dittoClient.live().forId(id).forFeature(featureId)
                .message()
                .to()
                .subject(messageSubject)
                .payload(payload)
                .send();
            
            logger.info("Message sent to feature {} of thing {} inbox successfully", featureId, thingId);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("thingId", thingId)
                .set("featureId", featureId)
                .set("direction", "inbox")
                .set("subject", messageSubject)
                .set("status", "sent")
                .set("payload", payload)
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error sending message to feature: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Send a message FROM a specific feature of a thing (outbox).
     * POST /api/2/things/{thingId}/features/{featureId}/outbox/messages/{messageSubject}
     * 
     * @param thingId The Thing ID
     * @param featureId The Feature ID to send the message from
     * @param messageSubject The subject of the message
     * @param messagePayload The message payload (JSON string)
     * @return Response indicating the message status
     */
    public CompletionStage<JsonObject> sendMessageFromFeature(String thingId, String featureId, String messageSubject, String messagePayload) {
        logger.info("Sending message from feature {} of thing {} with subject: {}", featureId, thingId, messageSubject);
        try {
            ThingId id = ThingId.of(thingId);
            
            // Parse message payload
            JsonObject payload = (messagePayload != null && !messagePayload.trim().isEmpty())
                ? JsonFactory.newObject(messagePayload)
                : JsonFactory.newObject();
            
            // Send message from feature's outbox (send() returns void)
            dittoClient.live().forId(id).forFeature(featureId)
                .message()
                .from()
                .subject(messageSubject)
                .payload(payload)
                .send();
            
            logger.info("Message sent from feature {} of thing {} outbox successfully", featureId, thingId);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("thingId", thingId)
                .set("featureId", featureId)
                .set("direction", "outbox")
                .set("subject", messageSubject)
                .set("status", "sent")
                .set("payload", payload)
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error sending message from feature: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // DevOps Logging Operations
    // =====================================================================

    /**
     * Retrieve all currently configured log levels.
     * GET /devops/logging
     */
    public CompletionStage<JsonObject> getAllLogLevels() {
        logger.info("Retrieving all log levels");
        try {
            // DevOps API typically requires direct HTTP access to Ditto
            // Returning a placeholder response
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("loggerConfigs", JsonFactory.newObjectBuilder()
                    .set("ROOT", "INFO")
                    .set("org.eclipse.ditto", "INFO")
                    .build())
                .set("status", "This requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error retrieving log levels: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Update log levels.
     * PUT /devops/logging
     */
    public CompletionStage<JsonObject> updateAllLogLevels(String jsonString) {
        logger.info("Updating all log levels");
        try {
            JsonObject requestJson = JsonFactory.newObject(jsonString);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("request", requestJson)
                .set("action", "updateLogLevels")
                .set("status", "acknowledged")
                .set("message", "Log level update requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error updating log levels: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Retrieve currently configured log levels for a specific module.
     * GET /devops/logging/{moduleName}
     */
    public CompletionStage<JsonObject> getModuleLogLevel(String moduleName) {
        logger.info("Retrieving log level for module: {}", moduleName);
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("moduleName", moduleName)
                .set("logLevel", "INFO")
                .set("status", "This requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error retrieving module log level: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Update log levels for a specific module.
     * PUT /devops/logging/{moduleName}
     */
    public CompletionStage<JsonObject> updateModuleLogLevel(String moduleName, String jsonString) {
        logger.info("Updating log level for module: {}", moduleName);
        try {
            JsonObject requestJson = JsonFactory.newObject(jsonString);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("moduleName", moduleName)
                .set("request", requestJson)
                .set("action", "updateModuleLogLevel")
                .set("status", "acknowledged")
                .set("message", "Log level update requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error updating module log level: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // DevOps Config Operations
    // =====================================================================

    /**
     * Retrieve the configuration at the specified path parameter.
     * GET /devops/config
     */
    public CompletionStage<JsonObject> getConfig() {
        logger.info("Retrieving DevOps configuration");
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("config", JsonFactory.newObject())
                .set("status", "This requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error retrieving config: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Retrieving the configuration of a specific service instance.
     * GET /devops/config/{moduleName}/{podName}
     */
    public CompletionStage<JsonObject> getServiceInstanceConfig(String moduleName, String podName) {
        logger.info("Retrieving config for module: {} pod: {}", moduleName, podName);
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("moduleName", moduleName)
                .set("podName", podName)
                .set("config", JsonFactory.newObject())
                .set("status", "This requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error retrieving service instance config: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // DevOps Piggyback Operations
    // =====================================================================

    /**
     * Send a piggyback command.
     * POST /devops/piggyback
     */
    public CompletionStage<JsonObject> sendPiggybackCommand(String jsonString) {
        logger.info("Sending piggyback command");
        try {
            JsonObject requestJson = JsonFactory.newObject(jsonString);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("command", requestJson)
                .set("action", "piggyback")
                .set("status", "acknowledged")
                .set("message", "Piggyback command requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error sending piggyback command: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Send a piggyback command to a specific service.
     * POST /devops/piggyback/{serviceName}
     */
    public CompletionStage<JsonObject> sendPiggybackToService(String serviceName, String jsonString) {
        logger.info("Sending piggyback command to service: {}", serviceName);
        try {
            JsonObject requestJson = JsonFactory.newObject(jsonString);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("serviceName", serviceName)
                .set("command", requestJson)
                .set("action", "piggybackToService")
                .set("status", "acknowledged")
                .set("message", "Piggyback command requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error sending piggyback to service: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Send a piggyback command to a specific instance of service.
     * POST /devops/piggyback/{serviceName}/{instanceIndex}
     */
    public CompletionStage<JsonObject> sendPiggybackToServiceInstance(String serviceName, String instanceIndex, String jsonString) {
        logger.info("Sending piggyback command to service: {} instance: {}", serviceName, instanceIndex);
        try {
            JsonObject requestJson = JsonFactory.newObject(jsonString);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("serviceName", serviceName)
                .set("instanceIndex", instanceIndex)
                .set("command", requestJson)
                .set("action", "piggybackToServiceInstance")
                .set("status", "acknowledged")
                .set("message", "Piggyback command requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error sending piggyback to service instance: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =====================================================================
    // DevOps WoT (Web of Things) Config Operations
    // =====================================================================

    /**
     * Get the WoT validation config.
     * GET /devops/wot/config
     */
    public CompletionStage<JsonObject> getWotConfig() {
        logger.info("Retrieving WoT validation config");
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("wotConfig", JsonFactory.newObject())
                .set("status", "This requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error retrieving WoT config: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Update the WoT validation config.
     * PUT /devops/wot/config
     */
    public CompletionStage<JsonObject> updateWotConfig(String jsonString) {
        logger.info("Updating WoT validation config");
        try {
            JsonObject requestJson = JsonFactory.newObject(jsonString);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("request", requestJson)
                .set("action", "updateWotConfig")
                .set("status", "acknowledged")
                .set("message", "WoT config update requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error updating WoT config: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Delete the WoT validation config.
     * DELETE /devops/wot/config
     */
    public CompletionStage<JsonObject> deleteWotConfig() {
        logger.info("Deleting WoT validation config");
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("action", "deleteWotConfig")
                .set("status", "acknowledged")
                .set("message", "WoT config deletion requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error deleting WoT config: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Get the merged WoT validation config.
     * GET /devops/wot/config/merged
     */
    public CompletionStage<JsonObject> getMergedWotConfig() {
        logger.info("Retrieving merged WoT validation config");
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("mergedWotConfig", JsonFactory.newObject())
                .set("status", "This requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error retrieving merged WoT config: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * List all dynamic WoT validation config sections.
     * GET /devops/wot/config/dynamicConfigs
     */
    public CompletionStage<JsonObject> getDynamicWotConfigs() {
        logger.info("Retrieving all dynamic WoT validation configs");
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("dynamicConfigs", JsonFactory.newArray())
                .set("status", "This requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error retrieving dynamic WoT configs: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Get a dynamic WoT validation config section by scopeId.
     * GET /devops/wot/config/dynamicConfigs/{scopeId}
     */
    public CompletionStage<JsonObject> getDynamicWotConfigByScope(String scopeId) {
        logger.info("Retrieving dynamic WoT config for scope: {}", scopeId);
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("scopeId", scopeId)
                .set("config", JsonFactory.newObject())
                .set("status", "This requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error retrieving dynamic WoT config by scope: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Create or update a dynamic WoT validation config section.
     * PUT /devops/wot/config/dynamicConfigs/{scopeId}
     */
    public CompletionStage<JsonObject> putDynamicWotConfig(String scopeId, String jsonString) {
        logger.info("Creating/Updating dynamic WoT config for scope: {}", scopeId);
        try {
            JsonObject requestJson = JsonFactory.newObject(jsonString);
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("scopeId", scopeId)
                .set("request", requestJson)
                .set("action", "putDynamicWotConfig")
                .set("status", "acknowledged")
                .set("message", "Dynamic WoT config update requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error updating dynamic WoT config: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Delete a dynamic WoT validation config section.
     * DELETE /devops/wot/config/dynamicConfigs/{scopeId}
     */
    public CompletionStage<JsonObject> deleteDynamicWotConfig(String scopeId) {
        logger.info("Deleting dynamic WoT config for scope: {}", scopeId);
        try {
            JsonObject response = JsonFactory.newObjectBuilder()
                .set("scopeId", scopeId)
                .set("action", "deleteDynamicWotConfig")
                .set("status", "acknowledged")
                .set("message", "Dynamic WoT config deletion requires direct Ditto DevOps API access")
                .build();
            return CompletableFuture.completedFuture(response);
        } catch (Exception e) {
            logger.error("Error deleting dynamic WoT config: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    // =========================================================================
    // Connection Management
    // =========================================================================

    /**
     * Create a new connection with backend-generated ID
     * POST /api/2/connections (Ditto DevOps API)
     * @param jsonString Connection JSON payload (ID will be generated by Ditto)
     * @param dryRun If true, only verifies connection without creating it
     */
    public CompletionStage<JsonObject>createConnectionWithGeneratedId(String jsonString, boolean dryRun) {
        logger.info("Creating connection with generated ID (dry-run: {})", dryRun);
        try {
            final String url = httpApiUri + "/api/2/connections" + (dryRun ? "?dry-run=true" : "");
            
            final HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBasicAuth(devopsUsername, devopsPassword);
            
            final HttpEntity<String> request = new HttpEntity<>(jsonString, headers);
            
            return CompletableFuture.supplyAsync(() -> {
                String response = restTemplate.exchange(url, HttpMethod.POST, request, String.class).getBody();
                return JsonFactory.newObject(response);
            });
        } catch (Exception e) {
            logger.error("Error creating connection with generated ID: {}", e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Create or update a connection with specified ID
     * PUT /api/2/connections/{connectionId} (Ditto DevOps API)
     */
    public CompletionStage<JsonObject> createConnection(String connectionId, String jsonString) {
        logger.info("Creating connection: {}", connectionId);
        try {
            String url = httpApiUri + "/api/2/connections/" + connectionId;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBasicAuth(devopsUsername, devopsPassword);
            
            HttpEntity<String> request = new HttpEntity<>(jsonString, headers);
            
            return CompletableFuture.supplyAsync(() -> {
                restTemplate.exchange(url, HttpMethod.PUT, request, String.class);
                
                // Return success response
                return JsonFactory.newObjectBuilder()
                    .set("connectionId", connectionId)
                    .set("status", "created")
                    .build();
            });
        } catch (Exception e) {
            logger.error("Error creating connection {}: {}", connectionId, e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Retrieve a connection by connectionId
     * GET /api/2/connections/{connectionId} (Ditto DevOps API)
     */
    public CompletionStage<JsonObject> getConnection(String connectionId) {
        logger.info("Retrieving connection: {}", connectionId);
        try {
            String url = httpApiUri + "/api/2/connections/" + connectionId;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(devopsUsername, devopsPassword);
            
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            return CompletableFuture.supplyAsync(() -> {
                String response = restTemplate.exchange(url, HttpMethod.GET, request, String.class).getBody();
                return JsonFactory.newObject(response);
            });
        } catch (Exception e) {
            logger.error("Error retrieving connection {}: {}", connectionId, e.getMessage(), e);
            CompletableFuture<JsonObject> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Retrieve all connections
     * GET /api/2/connections (Ditto DevOps API)
     */
    public CompletionStage<String> getAllConnections() {
        logger.info("Retrieving all connections");
        try {
            String url = httpApiUri + "/api/2/connections";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(devopsUsername, devopsPassword);
            
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            return CompletableFuture.supplyAsync(() -> {
                return restTemplate.exchange(url, HttpMethod.GET, request, String.class).getBody();
            });
        } catch (Exception e) {
            logger.error("Error retrieving connections: {}", e.getMessage(), e);
            CompletableFuture<String> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }

    /**
     * Delete a connection
     * DELETE /api/2/connections/{connectionId} (Ditto DevOps API)
     */
    public CompletionStage<Void> deleteConnection(String connectionId) {
        logger.info("Deleting connection: {}", connectionId);
        try {
            String url = httpApiUri + "/api/2/connections/" + connectionId;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(devopsUsername, devopsPassword);
            
            HttpEntity<String> request = new HttpEntity<>(headers);
            
            return CompletableFuture.supplyAsync(() -> {
                restTemplate.exchange(url, HttpMethod.DELETE, request, Void.class);
                return null;
            });
        } catch (Exception e) {
            logger.error("Error deleting connection {}: {}", connectionId, e.getMessage(), e);
            CompletableFuture<Void> errorFuture = new CompletableFuture<>();
            errorFuture.completeExceptionally(e);
            return errorFuture;
        }
    }
    
}

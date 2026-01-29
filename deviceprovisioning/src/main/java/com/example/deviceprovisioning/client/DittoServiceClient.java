package com.example.deviceprovisioning.client;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.example.deviceprovisioning.store.CompanyProvisioningStore;

@Component
public class DittoServiceClient {

    private static final Logger log =
            LoggerFactory.getLogger(DittoServiceClient.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final CompanyProvisioningStore provisioningStore;
    
    @Autowired
    private FeatureServiceClient featureServiceClient;

    public DittoServiceClient(
            RestTemplate restTemplate,
            CompanyProvisioningStore provisioningStore,
            @Value("${ditto-client-poc.base-url}") String baseUrl) {

        this.restTemplate = restTemplate;
        this.provisioningStore = provisioningStore;
        this.baseUrl = baseUrl;
      
    }

    // =========================================================
    // PUBLIC API
    // =========================================================

    public DittoProvisionContext provisionDevice(String companyId, String serialNumber, List<String> selectedFeatureIds) {

      String policyId = buildPolicyId(companyId, serialNumber);
      String thingId  = buildThingId(companyId, serialNumber);

        // Use selectedFeatureIds if provided, otherwise empty list
        List<String> features = (selectedFeatureIds != null && !selectedFeatureIds.isEmpty()) 
            ? selectedFeatureIds 
            : List.of();
        
        log.info("🚀 Starting Ditto provisioning | company={}, serial={}, features={}", companyId, serialNumber, features);

        try {
            createPolicy(policyId);
            createThing(thingId, policyId, features);

            String publisherConnectionId;
            String subscriberConnectionId;

            if (!provisioningStore.isCompanyProvisioned(companyId)) {

                log.info("🆕 First device for company {} → creating publisher + subscriber", companyId);

                publisherConnectionId = createPublisherConnection(companyId);
                subscriberConnectionId = createSubscriberConnection(companyId, serialNumber, thingId);

                provisioningStore.saveCompanyPublisher(companyId, publisherConnectionId);

            } else {

                log.info("♻ Company {} already provisioned → creating subscriber only", companyId);

                publisherConnectionId = provisioningStore.getPublisherConnection(companyId);
                subscriberConnectionId = createSubscriberConnection(companyId, serialNumber, thingId);
            }

            log.info("✅ Ditto provisioning successful | company={}, serial={}", companyId, serialNumber);

            return new DittoProvisionContext(
                    policyId,
                    thingId,
                    subscriberConnectionId
            );

        } catch (RestClientException ex) {
            log.error("❌ Ditto provisioning failed | company={}, serial={}", companyId, serialNumber, ex);
            throw new IllegalStateException("Ditto provisioning failed", ex);
        }
    }

    // =========================================================
    // POLICY
    // =========================================================

    private void createPolicy(String policyId) {
        String url = baseUrl + "/api/v1/policies/" + policyId;

        log.info("🔐 Creating policy {}", policyId);

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(policyPayload(), headers());

        restTemplate.exchange(url, HttpMethod.PUT, entity, Void.class);
    }

    // =========================================================
    // THING (WITH SELECTED FEATURES)
    // =========================================================

    private void createThing(String thingId, String policyId, List<String> featureNames) {
        String url = baseUrl + "/api/V1/things";

        log.info("📦 Creating thing {} with {} features", thingId, featureNames.size());

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(thingPayload(thingId, policyId, featureNames), headers());

        restTemplate.exchange(url, HttpMethod.POST, entity, Void.class);
    }

    // =========================================================
    // CONNECTIONS
    // =========================================================
private String createPublisherConnection(String companyId) {
    String url = baseUrl + "/api/v1/connections";

    log.info("📡 Creating PUBLISHER connection for company {}", companyId);

    Map<String, Object> payload = new HashMap<>();
    payload.put("name", "publisher-" + companyId);
    payload.put("connectionType", "mqtt");
    payload.put("connectionStatus", "open");
    payload.put("uri", "tcp://mosquitto:1883");
    payload.put("clientCount", 1);
    payload.put("failoverEnabled", true);
    payload.put("validateCertificates", true);
    payload.put("processorPoolSize", 1);

    // No sources for publisher
    payload.put("sources", List.of());

    // Targets
    Map<String, Object> target1 = new HashMap<>();
    target1.put("address", "ditto/{{thing:id}}/server");
    target1.put("topics", List.of("_/_/things/twin/events", "_/_/things/live/messages"));
    target1.put("qos", 0);
    target1.put("authorizationContext", List.of("nginx:ditto"));
    target1.put("headerMapping", Map.of());
    target1.put("payloadMapping", List.of("javascript"));

    Map<String, Object> target2 = new HashMap<>();
    target2.put("address", "ditto/{{thing:namespace}}/server");
    target2.put("topics", List.of("_/_/things/twin/events", "_/_/things/live/messages"));
    target2.put("qos", 0);
    target2.put("authorizationContext", List.of("nginx:ditto"));
    target2.put("headerMapping", Map.of());
    target2.put("payloadMapping", List.of("javascript"));

    payload.put("targets", List.of(target1, target2));

    // Mapping definitions
    Map<String, Object> jsOptions = new HashMap<>();
    jsOptions.put("incomingScript", "");
    jsOptions.put("outgoingScript", "");

    Map<String, Object> jsMapping = new HashMap<>();
    jsMapping.put("mappingEngine", "JavaScript");
    jsMapping.put("options", jsOptions);

    payload.put("mappingDefinitions", Map.of("javascript", jsMapping));
    payload.put("tags", List.of());

    return postConnection(url, payload);
}


  private String createSubscriberConnection(String companyId, String serialNumber, String thingId) {
    String url = baseUrl + "/api/v1/connections";

    log.info("📡 Creating SUBSCRIBER connection | company={}, serial={}", companyId, serialNumber);

    Map<String, Object> payload = new HashMap<>();
    payload.put("name", "subscriber-" + companyId + "-" + serialNumber);
    payload.put("connectionType", "mqtt");
    payload.put("connectionStatus", "open");
    payload.put("uri", "tcp://mosquitto:1883");
    payload.put("clientCount", 1);
    payload.put("failoverEnabled", true);
    payload.put("validateCertificates", true);
    payload.put("processorPoolSize", 1);

    // Sources
    Map<String, Object> source = new HashMap<>();
    source.put("addresses", List.of("ditto/" + thingId)); // or dynamic if needed
    source.put("consumerCount", 1);
    source.put("qos", 0);
    source.put("authorizationContext", List.of("nginx:ditto"));
    source.put("headerMapping", Map.of());
    source.put("payloadMapping", List.of("javascript"));

    // Reply target
    Map<String, Object> replyTarget = new HashMap<>();
    replyTarget.put("address", "{{header:reply-to}}");
    replyTarget.put("headerMapping", Map.of());
    replyTarget.put("expectedResponseTypes", List.of("response", "error"));
    replyTarget.put("enabled", true);

    source.put("replyTarget", replyTarget);

    payload.put("sources", List.of(source));

    // No targets for subscriber
    payload.put("targets", List.of());

    // Mapping definitions
    Map<String, Object> jsOptions = new HashMap<>();
    jsOptions.put("incomingScript",
        "function mapToDittoProtocolMsg(headers, textPayload, bytePayload, contentType) {\r\n" +
        "    const jsonString = String.fromCharCode.apply(null, new Uint8Array(bytePayload));\r\n" +
        "    const jsonData = JSON.parse(jsonString);\r\n" +
        "    const thingParts = jsonData.thingId.split(\":\");\r\n" +
        "    const namespace = thingParts[0];\r\n" +
        "    const thingName = thingParts[1];\r\n" +
        "    const destination = jsonData.destination;\r\n" +
        "    const deviceId = jsonData.deviceId;\r\n" +
        "    const featurePath = \"/features/\" + deviceId + \"/\" + destination;\r\n" +
        "    const updateValue = jsonData.parameters;\r\n" +
        "    return Ditto.buildDittoProtocolMsg(\r\n" +
        "        namespace,\r\n" +
        "        thingName,\r\n" +
        "        \"things\",\r\n" +
        "        \"twin\",\r\n" +
        "        \"commands\",\r\n" +
        "        \"modify\",\r\n" +
        "        featurePath,\r\n" +
        "        headers,\r\n" +
        "        updateValue\r\n" +
        "    );\r\n" +
        "}"
    );
    jsOptions.put("outgoingScript", "");

    Map<String, Object> jsMapping = new HashMap<>();
    jsMapping.put("mappingEngine", "JavaScript");
    jsMapping.put("options", jsOptions);

    payload.put("mappingDefinitions", Map.of("javascript", jsMapping));
    payload.put("tags", List.of());

    return postConnection(url, payload);
}

    private String postConnection(String url, Map<String, Object> payload) {
        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(payload, headers());

        ResponseEntity<String> response =
                restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        return extractId(response.getBody());
    }

    // =========================================================
    // PAYLOAD HELPERS
    // =========================================================

    private Map<String, Object> policyPayload() {
        return Map.of(
            "entries", Map.of(
                "DEFAULT", Map.of(
                    "subjects", Map.of(
                        "{{ request:subjectId }}",
                        Map.of("type", "policy creator")
                    ),
                    "resources", Map.of(
                        "policy:/", Map.of(
                            "grant", new String[]{"READ", "WRITE"},
                            "revoke", new String[]{}
                        ),
                        "thing:/", Map.of(
                            "grant", new String[]{"READ", "WRITE"},
                            "revoke", new String[]{}
                        ),
                        "message:/", Map.of(
                            "grant", new String[]{"READ", "WRITE"},
                            "revoke", new String[]{}
                        )
                    )
                )
            )
        );
    }

 private Map<String, Object> thingPayload(String thingId, String policyId, List<String> featureNames) {
        // Create features map from feature names
        Map<String, Object> features = new HashMap<>();
        for (String featureName : featureNames) {
            features.put(featureName, Map.of("properties", new HashMap<>()));
        }
        
        return Map.of(
                "thingId", thingId,
                "policyId", policyId,
                "features", features
        );
    }


    // =========================================================
// ID & NAMESPACE HELPERS
// =========================================================

private static final String ROOT_NAMESPACE = "org";

/**
 * Sanitize ID for Ditto - removes hyphens and special characters
 * Ditto namespaces must be alphanumeric (no hyphens, underscores, etc)
 */
private String sanitizeForDitto(String input) {
    return input.replaceAll("[^a-zA-Z0-9]", "");
}

private String companyNamespace(String companyId) {
    return ROOT_NAMESPACE + "." + sanitizeForDitto(companyId);
}

private String buildThingId(String companyId, String serialNumber) {
    return companyNamespace(companyId) + ":thing:" + sanitizeForDitto(serialNumber);
}

private String buildPolicyId(String companyId, String serialNumber) {
    return companyNamespace(companyId) + ":policy:" + sanitizeForDitto(serialNumber);
}

    // =========================================================
    // COMMON HELPERS
    // =========================================================

    private HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private String extractId(String responseBody) {
        Pattern pattern = Pattern.compile("\"id\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(responseBody);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalStateException("Failed to extract connection ID from response: " + responseBody);
    }
}

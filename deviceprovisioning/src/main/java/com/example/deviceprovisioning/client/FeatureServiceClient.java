package com.example.deviceprovisioning.client;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.example.deviceprovisioning.DTO.FeatureDTO;

@Component
public class FeatureServiceClient {

    private static final Logger log =
            LoggerFactory.getLogger(FeatureServiceClient.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${feature.service.base-url}")
    private String featureServiceBaseUrl;

    /**
     * Calls:
     * GET /api/v1/features/getAll
     */
    public List<FeatureDTO> getAllFeatures() {

        String url = featureServiceBaseUrl + "/api/v1/features/getAll";

        log.info("Calling Feature Service: {}", url);

        ResponseEntity<FeatureDTO[]> response =
                restTemplate.getForEntity(url, FeatureDTO[].class);

        FeatureDTO[] features = response.getBody();

        if (features == null) {
            log.warn("No features returned from Feature Service");
            return List.of();
        }

        return Arrays.asList(features);
    }
}

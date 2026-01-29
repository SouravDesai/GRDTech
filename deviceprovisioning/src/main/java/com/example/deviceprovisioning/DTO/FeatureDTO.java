package com.example.deviceprovisioning.DTO;

import java.util.Map;

public class FeatureDTO {

    private String featureName;
    private Map<String, Object> properties;

    public FeatureDTO() {
    }

    public FeatureDTO(String featureName, Map<String, Object> properties) {
        this.featureName = featureName;
        this.properties = properties;
    }

    public String getFeatureName() {
        return featureName;
    }

    public void setFeatureName(String featureName) {
        this.featureName = featureName;
    }

    public Map<String, Object> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties;
    }
}

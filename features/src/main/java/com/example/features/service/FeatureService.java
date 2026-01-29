package com.example.features.service;

import java.util.List;

import com.example.features.model.Feature;

public interface FeatureService {

    // CREATE
    Feature createFeature(Feature feature);

    // UPDATE
    Feature updateFeature(String featureName, Feature feature);

    // DELETE
    void deleteFeature(String featureName);

    // ================= GET APIs =================

    // GET all features
    List<Feature> getAllFeatures();

    // GET feature by name (ID)
    Feature getFeatureByName(String featureName);

    // GET features by companyId
    List<Feature> getFeaturesByCompanyId(String companyId);
}

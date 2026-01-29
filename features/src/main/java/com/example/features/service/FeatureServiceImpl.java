package com.example.features.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.features.model.Feature;
import com.example.features.repository.FeatureRepository;

@Service
public class FeatureServiceImpl implements FeatureService {

    @Autowired
    private FeatureRepository featureRepository;

    // CREATE
    @Override
    public Feature createFeature(Feature feature) {
        return featureRepository.save(feature);
    }

    // UPDATE
    @Override
    public Feature updateFeature(String featureName, Feature feature) {
        featureRepository.findById(featureName)
                .orElseThrow(() -> new RuntimeException("Feature not found with name: " + featureName));

        feature.setFeatureName(featureName);
        return featureRepository.save(feature);
    }

    // DELETE
    @Override
    public void deleteFeature(String featureName) {
        featureRepository.deleteById(featureName);
    }

    // ================= GET APIs =================

    // GET all features
    @Override
    public List<Feature> getAllFeatures() {
        return featureRepository.findAll();
    }

    // GET feature by name
    @Override
    public Feature getFeatureByName(String featureName) {
        return featureRepository.findById(featureName).orElse(null);
    }

    // GET features by companyId
    @Override
    public List<Feature> getFeaturesByCompanyId(String companyId) {
        return featureRepository.findAll()
                .stream()
                .filter(f -> companyId.equals(f.getCompanyId()))
                .collect(Collectors.toList());
    }
}

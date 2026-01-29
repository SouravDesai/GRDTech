package com.example.features.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.features.model.Feature;
import com.example.features.service.FeatureService;

@RestController
@RequestMapping("/api/v1/features")
public class FeatureController {

    private static final Logger log = LoggerFactory.getLogger(FeatureController.class);

    @Autowired
    private FeatureService featureService;

    // ================= CREATE =================
    @PostMapping("/create")
    public ResponseEntity<Feature> createFeature(@RequestBody Feature feature) {
        log.info("Create Feature | name={}", feature.getFeatureName());
        return ResponseEntity.ok(featureService.createFeature(feature));
    }

    // ================= UPDATE =================
    @PutMapping("/update/{featureName}")
    public ResponseEntity<Feature> updateFeature(
            @PathVariable String featureName,
            @RequestBody Feature feature) {

        log.info("Update Feature | name={}", featureName);
        return ResponseEntity.ok(featureService.updateFeature(featureName, feature));
    }

    // ================= DELETE =================
    @DeleteMapping("/delete/{featureName}")
    public ResponseEntity<String> deleteFeature(@PathVariable String featureName) {

        featureService.deleteFeature(featureName);
        return ResponseEntity.ok("Feature deleted successfully");
    }

    // ================= GET BY FEATURE NAME =================
    @GetMapping("/get/{featureName}")
    public ResponseEntity<?> getFeatureByName(@PathVariable String featureName) {

        Feature feature = featureService.getFeatureByName(featureName);

        if (feature == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feature not found with name: " + featureName);
        }
        return ResponseEntity.ok(feature);
    }

    // ================= GET BY COMPANY ID =================
    @GetMapping("/getAll/{companyId}")
    public ResponseEntity<List<Feature>> getFeaturesByCompanyId(
            @PathVariable String companyId) {

        return ResponseEntity.ok(featureService.getFeaturesByCompanyId(companyId));
    
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<Feature>> getAllFeatures() {
        return ResponseEntity.ok(featureService.getAllFeatures());
    }
}
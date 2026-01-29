package com.example.features.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.features.model.Feature;

public interface FeatureRepository extends MongoRepository<Feature, String> {

    // 🔹 OPTIONAL GET API SUPPORT
    List<Feature> findByCompanyId(String companyId);
}

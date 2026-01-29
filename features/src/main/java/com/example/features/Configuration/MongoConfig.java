package com.example.features.Configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "com.example.features.Repository")
public class MongoConfig {
    // No extra configuration required for basic usage
}

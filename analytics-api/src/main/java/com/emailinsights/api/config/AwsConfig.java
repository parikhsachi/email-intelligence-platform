package com.emailinsights.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.regions.Region;

/**
 * AWS service configuration for Spring Boot.
 * Configures DynamoDB client for querying analytics data.
 * Only active when NOT using mock profile.
 */
@Configuration
@Profile("!mock")
public class AwsConfig {
    
    @Bean
    public DynamoDbClient dynamoDbClient() {
        return DynamoDbClient.builder()
            .region(Region.US_EAST_1) // Configure as needed
            .build();
    }
}

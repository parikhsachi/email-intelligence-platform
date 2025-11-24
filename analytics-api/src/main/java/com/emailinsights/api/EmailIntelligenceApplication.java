package com.emailinsights.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Email Intelligence Analytics API
 * 
 * Spring Boot application providing REST endpoints for
 * email analytics dashboard queries.
 */
@SpringBootApplication
public class EmailIntelligenceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(EmailIntelligenceApplication.class, args);
    }
}

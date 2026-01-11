package com.engagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Employee Engagement Platform - Main Application Entry Point
 * 
 * This application serves as a reference implementation for a Cloud Engineering course,
 * demonstrating enterprise-grade Spring Boot development practices.
 * 
 * @author Cloud Engineering Course
 * @version 0.0.1-SNAPSHOT
 */
@SpringBootApplication
@EnableJpaAuditing
public class EngagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EngagementApplication.class, args);
    }
}

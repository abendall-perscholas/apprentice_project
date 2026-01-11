package com.engagement.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CORS (Cross-Origin Resource Sharing) configuration.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 310.3: CORS & API Gateway
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * CORS is required when frontend and backend run on different origins.
 * An "origin" consists of: protocol + domain + port.
 * 
 * Example:
 *   Frontend: http://localhost:3000 (React)
 *   Backend:  http://localhost:8080 (Spring Boot)
 *   These are DIFFERENT origins - CORS is required!
 * 
 * How CORS Works:
 * 
 * 1. Simple Requests (GET, POST with simple content types)
 *    - Browser adds "Origin" header to request
 *    - Server responds with "Access-Control-Allow-Origin" header
 *    - Browser checks if origin is allowed
 * 
 * 2. Preflight Requests (PUT, DELETE, custom headers)
 *    - Browser sends OPTIONS request FIRST (preflight)
 *    - Server responds with allowed methods, headers, origins
 *    - If preflight passes, browser sends actual request
 * 
 * Why maxAge Matters:
 *   - Caches preflight response for specified seconds
 *   - Reduces OPTIONS requests (performance optimization)
 *   - 3600 seconds = 1 hour cache
 * 
 * Security Warning:
 *   - NEVER use setAllowedOrigins("*") with setAllowCredentials(true)
 *   - This is a security vulnerability!
 *   - Always specify exact origins when credentials are allowed
 * 
 * @see SecurityConfig for integration with Spring Security
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Configuration
public class CorsConfig {
    
    @Value("${cors.allowed-origins:http://localhost:3000,http://localhost:5173}")
    private List<String> allowedOrigins;
    
    @Value("${cors.max-age:3600}")
    private long maxAge;
    
    /**
     * Configure CORS for all API endpoints.
     * 
     * @return CorsConfigurationSource bean used by Spring Security
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        
        // Allowed origins (configured per environment via application.properties)
        config.setAllowedOrigins(allowedOrigins);
        
        // Allowed HTTP methods (including OPTIONS for preflight)
        config.setAllowedMethods(List.of(
            "GET",
            "POST", 
            "PUT", 
            "DELETE", 
            "PATCH",
            "OPTIONS"  // Required for preflight requests
        ));
        
        // Allowed headers (including Authorization for JWT)
        config.setAllowedHeaders(List.of(
            "Authorization",  // For JWT token
            "Content-Type",   // For JSON requests
            "Accept",
            "Origin",
            "X-Requested-With"
        ));
        
        // Exposed headers (frontend JavaScript can read these)
        config.setExposedHeaders(List.of(
            "Authorization",
            "Content-Disposition"  // For file downloads
        ));
        
        // Allow credentials (cookies, Authorization header)
        config.setAllowCredentials(true);
        
        // Cache preflight response (reduces OPTIONS requests)
        config.setMaxAge(maxAge);
        
        // Apply to all /api/** endpoints
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        
        return source;
    }
}

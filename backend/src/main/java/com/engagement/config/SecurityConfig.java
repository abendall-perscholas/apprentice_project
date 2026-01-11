package com.engagement.config;

import com.engagement.security.JwtAuthenticationFilter;
import com.engagement.security.RateLimitingFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration for JWT-based authentication.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309.7: Spring Security & JWT
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This class demonstrates Spring Security configuration for a REST API.
 * 
 * Key Concepts:
 * 
 * 1. @EnableWebSecurity (Lesson 309.7)
 *    - Enables Spring Security's web security support
 *    - Creates the springSecurityFilterChain bean
 * 
 * 2. @EnableMethodSecurity (Lesson 309.7)
 *    - Enables @PreAuthorize, @PostAuthorize, @Secured annotations
 *    - Allows role-based access control at method level
 *    - Example: @PreAuthorize("hasRole('ADMIN')")
 * 
 * 3. SecurityFilterChain (Lesson 309.7)
 *    - Spring Security 6.x uses component-based configuration
 *    - Replaces WebSecurityConfigurerAdapter (deprecated)
 *    - Each request passes through this filter chain
 * 
 * 4. Stateless Session Management (Lesson 309.7)
 *    - REST APIs should be stateless (no server-side session)
 *    - Each request contains all info needed (JWT token)
 *    - Enables horizontal scaling without session replication
 * 
 * 5. CSRF Disabled (Lesson 309.7)
 *    - CSRF protection is for browser-based form submissions
 *    - Not needed for stateless JWT APIs (no cookies)
 *    - If using cookies for auth, CSRF MUST be enabled
 * 
 * @see JwtAuthenticationFilter
 * @see CorsConfig
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // Enables @PreAuthorize, @PostAuthorize, @Secured
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final RateLimitingFilter rateLimitingFilter;
    private final CorsConfig corsConfig;
    
    /**
     * Configure the security filter chain.
     * 
     * The filter chain processes each HTTP request in order:
     * 1. CORS filter (handles preflight OPTIONS requests)
     * 2. CSRF filter (disabled for stateless API)
     * 3. JWT authentication filter (validates token, sets SecurityContext)
     * 4. Authorization filter (checks if user has required role)
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Enable CORS with our configuration
            .cors(cors -> cors.configurationSource(corsConfig.corsConfigurationSource()))
            
            /*
             * Disable CSRF for stateless REST API.
             * 
             * CSRF (Cross-Site Request Forgery) protection prevents attackers
             * from tricking users into making unwanted requests. However:
             * - CSRF relies on session cookies to identify the user
             * - Our API uses JWT tokens in the Authorization header
             * - Tokens are not automatically sent by the browser (unlike cookies)
             * - Therefore, CSRF attacks are not possible with JWT auth
             */
            .csrf(csrf -> csrf.disable())
            
            // Stateless session management (no server-side sessions)
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Authorization rules (evaluated in order, first match wins)
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - no authentication required
                .requestMatchers("/api/auth/**").permitAll()
                
                // Actuator health endpoint (used by load balancers, Kubernetes)
                .requestMatchers("/actuator/health").permitAll()
                
                // OpenAPI documentation - consider restricting in production
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            
            // Security headers configuration
            .headers(headers -> headers
                // Prevent clickjacking attacks - only allow same origin framing
                .frameOptions(frame -> frame.deny())
            )
            
            /*
             * Add rate limiting filter first (before authentication).
             * This protects auth endpoints from brute-force attacks.
             * See: RateLimitingFilter, Module 309.7
             */
            .addFilterBefore(rateLimitingFilter, UsernamePasswordAuthenticationFilter.class)
            
            // Add JWT filter before UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    /**
     * Password encoder for hashing passwords.
     * 
     * BCrypt is the recommended algorithm:
     * - Adaptive (can increase rounds over time)
     * - Built-in salt
     * - Resistant to rainbow table attacks
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Authentication manager for programmatic authentication.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}

package com.engagement.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT Authentication Filter.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309.7: Spring Security & JWT
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This filter integrates JWT authentication with Spring Security.
 * 
 * Key Concepts:
 * 
 * 1. OncePerRequestFilter (Lesson 309.7)
 *    - Guarantees single execution per request
 *    - Handles forwards and includes correctly
 *    - Base class for custom authentication filters
 * 
 * 2. Filter Chain (Lesson 309.7)
 *    - Request passes through multiple filters
 *    - Each filter can: process, modify, or reject request
 *    - filterChain.doFilter() passes to next filter
 * 
 * 3. SecurityContextHolder (Lesson 309.7)
 *    - Thread-local storage for authentication
 *    - After setting auth here, controllers can access it
 *    - @AuthenticationPrincipal injects the principal (userId)
 * 
 * 4. UsernamePasswordAuthenticationToken (Lesson 309.7)
 *    - Spring Security's standard auth token
 *    - Principal: The authenticated identity (we use userId)
 *    - Credentials: Password (null after authentication)
 *    - Authorities: Granted roles (ROLE_ADMIN, ROLE_EMPLOYEE)
 * 
 * Request Flow:
 *   1. Client sends: Authorization: Bearer eyJhbGc...
 *   2. Filter extracts token, validates signature/expiry
 *   3. Filter extracts userId and role from claims
 *   4. Filter creates Authentication and sets in SecurityContext
 *   5. Controller receives authenticated request
 * 
 * @see JwtService for token generation and validation
 * @see SecurityConfig for filter chain configuration
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtService jwtService;
    
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        
        // Skip if already authenticated
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // Extract Authorization header
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // No token present - continue without authentication
            filterChain.doFilter(request, response);
            return;
        }
        
        // Extract token (remove "Bearer " prefix)
        String token = authHeader.substring(7);
        
        try {
            if (jwtService.isTokenValid(token)) {
                // Extract claims
                Long userId = jwtService.extractUserId(token);
                String role = jwtService.extractRole(token);
                
                log.debug("Valid JWT for user {} with role {}", userId, role);
                
                // Create authentication token
                // Principal is the user ID (accessible via @AuthenticationPrincipal)
                UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(
                                userId,  // Principal
                                null,    // Credentials (not needed after authentication)
                                List.of(new SimpleGrantedAuthority("ROLE_" + role))
                        );
                
                // Add request details
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );
                
                // Set authentication in context
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            log.warn("Failed to process JWT: {}", e.getMessage());
            // Don't throw - just continue without authentication
            // Security config will handle unauthenticated requests
        }
        
        filterChain.doFilter(request, response);
    }
}

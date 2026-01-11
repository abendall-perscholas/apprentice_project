# STORY-033: Configure JWT Authentication and Security

**Module:** Web Services and Microservices (309)  
**Date Range:** 4/6 - 4/7  
**Story Points:** 5

---

## What You're Building

Spring Security configuration with JWT authentication. This protects API endpoints, validates tokens on each request, and provides the current user context to controllers.

---

## Deliverables

| File | Purpose |
|------|---------|
| `config/SecurityConfig.java` | Security filter chain configuration |
| `security/JwtTokenProvider.java` | JWT creation and validation |
| `security/JwtAuthenticationFilter.java` | Filter to validate JWT on requests |
| `security/CustomUserDetailsService.java` | Load user from database |

---

## How JWT Authentication Works

```
1. LOGIN REQUEST
   ┌─────────┐                           ┌─────────┐
   │ Client  │ ─POST /api/auth/login───> │ Server  │
   │         │ {email, password}         │         │
   └─────────┘                           └────┬────┘
                                              │ Validate credentials
                                              │ Generate JWT token
   ┌─────────┐                           ┌────▼────┐
   │ Client  │ <──{token, user}───────── │ Server  │
   └────┬────┘                           └─────────┘
        │
        │ Store token in localStorage
        ▼

2. SUBSEQUENT REQUESTS
   ┌─────────┐                           ┌─────────┐
   │ Client  │ ─GET /api/orders────────> │ Server  │
   │         │ Authorization: Bearer JWT │         │
   └─────────┘                           └────┬────┘
                                              │ Validate JWT
                                              │ Extract user from token
                                              │ Process request
   ┌─────────┐                           ┌────▼────┐
   │ Client  │ <───{orders}───────────── │ Server  │
   └─────────┘                           └─────────┘
```

---

## Acceptance Criteria

```gherkin
Given valid credentials
When I login
Then I should receive a valid JWT token

Given a valid JWT token
When I include it in the Authorization header
Then I should access protected endpoints

Given an expired or invalid token
When I make a request
Then I should receive a 401 Unauthorized

Given I am an employee
When I try to access admin endpoints
Then I should receive a 403 Forbidden

Given public endpoints
When I access them without a token
Then they should work normally
```

---

## Your Task

### Step 1: Create CustomUserDetailsService

**File:** `security/CustomUserDetailsService.java`

```java
package com.company.engagement.security;

import com.company.engagement.entity.User;
import com.company.engagement.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Loads user from database for Spring Security.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        // TODO: Check if user is active
        if (!user.getIsActive()) {
            throw new UsernameNotFoundException("User is deactivated: " + email);
        }

        // TODO: Create Spring Security UserDetails
        // Role is prefixed with "ROLE_" for Spring Security
        return new org.springframework.security.core.userdetails.User(
            user.getEmail(),
            user.getPasswordHash(),
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
}
```

### Step 2: Create JwtTokenProvider

**File:** `security/JwtTokenProvider.java`

```java
package com.company.engagement.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT token generation and validation.
 */
@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;  // milliseconds

    /**
     * Generate a signing key from the secret.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generate JWT token for authenticated user.
     */
    public String generateToken(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
            .subject(userDetails.getUsername())
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(getSigningKey())
            .compact();
    }

    /**
     * Extract username (email) from token.
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();

        return claims.getSubject();
    }

    /**
     * Validate the token.
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Log the error (token expired, malformed, etc.)
            return false;
        }
    }
}
```

### Step 3: Create JwtAuthenticationFilter

**File:** `security/JwtAuthenticationFilter.java`

```java
package com.company.engagement.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter that validates JWT token on each request.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider,
                                   CustomUserDetailsService userDetailsService) {
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) 
            throws ServletException, IOException {

        try {
            // TODO: Extract JWT from Authorization header
            String jwt = getJwtFromRequest(request);

            // TODO: If token exists and is valid, set authentication
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                String username = tokenProvider.getUsernameFromToken(jwt);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                    );
                authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            // Log error but continue - will be unauthenticated
            logger.error("Could not set user authentication", ex);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extract Bearer token from Authorization header.
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

### Step 4: Create SecurityConfig

**File:** `config/SecurityConfig.java`

```java
package com.company.engagement.config;

import com.company.engagement.security.CustomUserDetailsService;
import com.company.engagement.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // Enables @PreAuthorize
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,
                          CustomUserDetailsService userDetailsService) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF (we use JWT, not cookies)
            .csrf(csrf -> csrf.disable())
            
            // Enable CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // Stateless session (no server-side session)
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Configure authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/rewards/**").permitAll()
                
                // H2 console (dev only)
                .requestMatchers("/h2-console/**").permitAll()
                
                // Admin endpoints require ADMIN role
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            
            // Add JWT filter before UsernamePasswordAuthenticationFilter
            .addFilterBefore(jwtAuthenticationFilter, 
                UsernamePasswordAuthenticationFilter.class)
            
            // H2 console needs frames
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173")); // Vite dev server
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

---

## How This Connects to Frontend

The frontend stores the JWT token and sends it with each request:

```typescript
// Frontend: services/api.ts
const BASE_URL = import.meta.env.VITE_API_URL;

export async function fetchWithAuth(url: string, options: RequestInit = {}) {
  const token = localStorage.getItem('auth_token');
  
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
    ...options.headers,
  };

  const response = await fetch(`${BASE_URL}${url}`, {
    ...options,
    headers,
  });

  if (response.status === 401) {
    // Token expired or invalid
    localStorage.removeItem('auth_token');
    window.location.href = '/login';
  }

  return response;
}
```

---

## Verification

- [ ] Login returns a valid JWT token
- [ ] Token can be decoded (jwt.io) and shows correct payload
- [ ] Protected endpoints return 401 without token
- [ ] Protected endpoints work with valid token
- [ ] Admin endpoints return 403 for employees
- [ ] Admin endpoints work for admin users
- [ ] Token expiration works correctly
- [ ] CORS allows frontend origin

---

## Test Your Security

```bash
# Login and get token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@company.com","password":"password123"}'

# Use token to access protected endpoint
curl http://localhost:8080/api/orders \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"

# Try without token (should get 401)
curl http://localhost:8080/api/orders
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Spring Security filter chain architecture
- [ ] JWT token structure and signing
- [ ] Stateless authentication with tokens
- [ ] UserDetailsService for loading user data
- [ ] OncePerRequestFilter for custom filters
- [ ] @PreAuthorize for method-level security
- [ ] CORS configuration for SPA frontends

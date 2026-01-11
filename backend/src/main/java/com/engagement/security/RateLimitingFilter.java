package com.engagement.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import io.lettuce.core.api.StatefulRedisConnection;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.function.Supplier;

/**
 * Redis-backed rate limiting filter for authentication endpoints.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309.7: Spring Security & Rate Limiting
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This is PRODUCTION-READY rate limiting using Redis as the distributed store.
 * 
 * Why Redis-Backed Rate Limiting?
 * ───────────────────────────────
 * 
 * ❌ IN-MEMORY RATE LIMITING PROBLEMS:
 *    - Multiple server instances = each has separate counters
 *    - Attacker gets (limit × number_of_servers) requests
 *    - Server restart = all limits reset (attack window)
 *    - Memory grows unbounded (no cleanup of old IPs)
 *    - Can't share state across data centers
 * 
 * ✅ REDIS-BACKED RATE LIMITING:
 *    - Single source of truth across ALL instances
 *    - Survives server restarts and deployments
 *    - Automatic TTL cleanup (no memory leaks)
 *    - Scales horizontally with Redis Cluster
 *    - Sub-millisecond performance
 * 
 * Token Bucket Algorithm (Bucket4j):
 * ──────────────────────────────────
 * 
 * 1. Each client (by IP) gets a "bucket" with N tokens
 * 2. Each request consumes 1 token
 * 3. Tokens refill at a steady rate (greedy refill)
 * 4. Empty bucket = 429 Too Many Requests
 * 
 * Example with our config (10 req/minute, greedy refill):
 *   - Start: 10 tokens available
 *   - 5 rapid requests: 5 tokens remain
 *   - Wait 30 seconds: ~5 tokens refill (10 per 60s = 1 per 6s)
 *   - 10 tokens again
 * 
 * AWS Architecture:
 * ─────────────────
 * 
 *    ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
 *    │   EC2 #1    │     │   EC2 #2    │     │   EC2 #3    │
 *    │  (Backend)  │     │  (Backend)  │     │  (Backend)  │
 *    └──────┬──────┘     └──────┬──────┘     └──────┬──────┘
 *           │                   │                   │
 *           └───────────────────┼───────────────────┘
 *                               │
 *                    ┌──────────▼──────────┐
 *                    │   AWS ElastiCache   │
 *                    │   (Redis Cluster)   │
 *                    │                     │
 *                    │  rate:limit:1.2.3.4 │
 *                    │  rate:limit:5.6.7.8 │
 *                    │        ...          │
 *                    └─────────────────────┘
 * 
 * @see RedisConfig
 * @see SecurityConfig
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitingFilter extends OncePerRequestFilter {
    
    private final StatefulRedisConnection<String, byte[]> redisConnection;
    
    /**
     * Maximum requests allowed per window.
     * Configurable via application properties.
     */
    @Value("${rate-limit.requests:10}")
    private int maxRequests;
    
    /**
     * Time window in seconds.
     */
    @Value("${rate-limit.window-seconds:60}")
    private int windowSeconds;
    
    /**
     * Redis key prefix for rate limit buckets.
     */
    private static final String KEY_PREFIX = "rate:limit:";
    
    /**
     * Bucket4j proxy manager for distributed buckets.
     */
    private ProxyManager<String> proxyManager;
    
    /**
     * Bucket configuration supplier (created once, reused).
     */
    private Supplier<BucketConfiguration> bucketConfigSupplier;
    
    @PostConstruct
    public void init() {
        // Initialize the Bucket4j proxy manager with Redis backend
        this.proxyManager = LettuceBasedProxyManager.builderFor(redisConnection)
            .withExpirationStrategy(
                io.github.bucket4j.distributed.ExpirationAfterWriteStrategy
                    .basedOnTimeForRefillingBucketUpToMax(
                        Duration.ofSeconds(windowSeconds * 2) // TTL = 2x window for safety
                    )
            )
            .build();
        
        // Create the bucket configuration (reused for all clients)
        this.bucketConfigSupplier = () -> BucketConfiguration.builder()
            .addLimit(Bandwidth.classic(
                maxRequests,
                Refill.greedy(maxRequests, Duration.ofSeconds(windowSeconds))
            ))
            .build();
        
        log.info("Rate limiting initialized: {} requests per {} seconds (Redis-backed)",
            maxRequests, windowSeconds);
    }
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        
        // Only rate limit authentication endpoints
        String path = request.getRequestURI();
        if (!path.startsWith("/api/auth")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String clientIp = getClientIp(request);
        String bucketKey = KEY_PREFIX + clientIp;
        
        // Get or create bucket from Redis
        Bucket bucket = proxyManager.builder()
            .build(bucketKey, bucketConfigSupplier);
        
        if (bucket.tryConsume(1)) {
            // Request allowed - add rate limit headers for transparency
            long remainingTokens = bucket.getAvailableTokens();
            response.setHeader("X-RateLimit-Limit", String.valueOf(maxRequests));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(remainingTokens));
            response.setHeader("X-RateLimit-Reset", String.valueOf(windowSeconds));
            
            log.debug("Rate limit check passed for IP: {} ({} remaining)", 
                clientIp, remainingTokens);
            filterChain.doFilter(request, response);
        } else {
            // Rate limit exceeded
            log.warn("Rate limit exceeded for IP: {} on path: {}", clientIp, path);
            sendRateLimitExceededResponse(response);
        }
    }
    
    /**
     * Extract client IP address from request.
     * 
     * Handles proxied requests by checking X-Forwarded-For header.
     * AWS ALB and CloudFront set this header automatically.
     */
    private String getClientIp(HttpServletRequest request) {
        // Check X-Forwarded-For (set by load balancers, proxies)
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // First IP in comma-separated list is the original client
            return xForwardedFor.split(",")[0].trim();
        }
        
        // Check X-Real-IP (set by some proxies like Nginx)
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        // Fallback to remote address
        return request.getRemoteAddr();
    }
    
    /**
     * Send 429 Too Many Requests response with helpful headers.
     */
    private void sendRateLimitExceededResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Retry-After", String.valueOf(windowSeconds));
        response.setHeader("X-RateLimit-Limit", String.valueOf(maxRequests));
        response.setHeader("X-RateLimit-Remaining", "0");
        
        String jsonResponse = String.format("""
            {
                "error": "Too Many Requests",
                "message": "Rate limit exceeded. Maximum %d requests per %d seconds.",
                "retryAfter": %d
            }
            """, maxRequests, windowSeconds, windowSeconds);
        
        response.getWriter().write(jsonResponse);
    }
}

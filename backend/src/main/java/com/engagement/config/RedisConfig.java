package com.engagement.config;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.ByteArrayCodec;
import io.lettuce.core.codec.RedisCodec;
import io.lettuce.core.codec.StringCodec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis configuration for distributed caching and rate limiting.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309.7: Rate Limiting & Module 311: AWS Deployment
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * Why Redis for Rate Limiting?
 * 
 * 1. DISTRIBUTED STATE
 *    - In-memory rate limiting FAILS with multiple instances
 *    - Each server would have its own counters (user gets 5 req × N servers)
 *    - Redis provides a single source of truth across all instances
 * 
 * 2. PERSISTENCE
 *    - Server restarts don't reset rate limits
 *    - Attackers can't bypass limits by waiting for deployments
 * 
 * 3. PERFORMANCE
 *    - Redis is blazing fast (100k+ ops/sec)
 *    - Sub-millisecond latency for rate limit checks
 *    - Native TTL support for automatic cleanup
 * 
 * 4. AWS INTEGRATION
 *    - AWS ElastiCache provides managed Redis
 *    - No operational overhead for Redis cluster management
 *    - Automatic failover with Redis Cluster mode
 * 
 * Configuration by Environment:
 * - local: Docker Redis on localhost:6379
 * - dev:   ElastiCache in same VPC
 * - prod:  ElastiCache with encryption + auth
 * 
 * @see RateLimitingFilter
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Configuration
public class RedisConfig {
    
    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;
    
    @Value("${spring.data.redis.port:6379}")
    private int redisPort;
    
    @Value("${spring.data.redis.password:}")
    private String redisPassword;
    
    /**
     * Create Lettuce Redis client for Bucket4j.
     * Bucket4j requires direct access to Lettuce client (not Spring's RedisTemplate).
     */
    @Bean
    public RedisClient redisClient() {
        RedisURI.Builder uriBuilder = RedisURI.builder()
            .withHost(redisHost)
            .withPort(redisPort);
        
        if (redisPassword != null && !redisPassword.isEmpty()) {
            uriBuilder.withPassword(redisPassword.toCharArray());
        }
        
        return RedisClient.create(uriBuilder.build());
    }
    
    /**
     * Connection for Bucket4j rate limiting.
     * Uses byte array codec for Bucket4j's serialization.
     */
    @Bean
    public StatefulRedisConnection<String, byte[]> rateLimitConnection(RedisClient redisClient) {
        return redisClient.connect(RedisCodec.of(StringCodec.UTF8, ByteArrayCodec.INSTANCE));
    }
    
    /**
     * Standard Redis template for other caching needs.
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        return template;
    }
}

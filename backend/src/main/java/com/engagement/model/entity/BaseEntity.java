package com.engagement.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Base entity class providing common fields for all entities.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 305: JDBC & Hibernate
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This class demonstrates several important JPA concepts:
 * 
 * 1. @MappedSuperclass (Lesson 305.5 - Entity Relationships)
 *    - NOT an entity itself - no "base_entity" table is created
 *    - Child entities INHERIT these fields into their own tables
 *    - Alternative patterns: @Entity with @Inheritance strategy
 * 
 * 2. @EntityListeners with AuditingEntityListener (Lesson 305.4)
 *    - Enables automatic timestamp population
 *    - Requires @EnableJpaAuditing on a @Configuration class
 * 
 * 3. @CreatedDate / @LastModifiedDate (Lesson 305.4 - CRUD Operations)
 *    - Spring Data JPA automatically sets these on persist/update
 *    - createdAt: Set once when entity is first saved
 *    - updatedAt: Updated every time entity is modified
 * 
 * Teaching Points:
 * - Reduces code duplication across entities
 * - Enforces consistent audit trail
 * - updatable=false prevents accidental modification of createdAt
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class BaseEntity {
    
    /**
     * Primary key with auto-generation.
     * 
     * GenerationType.IDENTITY uses the database's auto-increment feature.
     * For MySQL: AUTO_INCREMENT
     * For PostgreSQL: SERIAL
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Timestamp when entity was created.
     * Set automatically by Spring Data JPA auditing.
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when entity was last modified.
     * Updated automatically by Spring Data JPA auditing.
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

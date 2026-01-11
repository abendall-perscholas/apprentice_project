package com.engagement.service;

import com.engagement.dto.request.CreateRewardRequest;
import com.engagement.dto.request.UpdateRewardRequest;
import com.engagement.dto.response.RewardResponse;
import com.engagement.exception.ResourceNotFoundException;
import com.engagement.model.entity.Reward;
import com.engagement.model.entity.User;
import com.engagement.repository.RewardRepository;
import com.engagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for Reward operations.
 * 
 * Responsibilities:
 * - CRUD for rewards (admin)
 * - List available rewards (all users)
 * - Stock management
 * 
 * @see RewardResponse
 * @see CreateRewardRequest
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RewardService {
    
    private final RewardRepository rewardRepository;
    private final UserRepository userRepository;
    
    /**
     * Get all available rewards.
     * 
     * Returns rewards that are active and in stock.
     */
    public List<RewardResponse> getAllAvailableRewards() {
        log.debug("Fetching all available rewards");
        return rewardRepository.findAllAvailable()
                .stream()
                .map(RewardResponse::from)
                .toList();
    }
    
    /**
     * Get all rewards (including inactive).
     * 
     * Admin view for managing all rewards.
     */
    public List<RewardResponse> getAllRewards() {
        log.debug("Fetching all rewards");
        return rewardRepository.findAll()
                .stream()
                .map(RewardResponse::from)
                .toList();
    }
    
    /**
     * Get rewards affordable for a specific user.
     * 
     * Filters to rewards the user can afford based on their points balance.
     */
    public List<RewardResponse> getAffordableRewards(Long userId) {
        log.debug("Fetching affordable rewards for user {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        return rewardRepository.findAffordableRewards(user.getPointsBalance())
                .stream()
                .map(RewardResponse::from)
                .toList();
    }
    
    /**
     * Get single reward by ID.
     * 
     * @throws ResourceNotFoundException if reward doesn't exist
     */
    public RewardResponse getRewardById(Long id) {
        log.debug("Fetching reward with id: {}", id);
        Reward reward = findRewardOrThrow(id);
        return RewardResponse.from(reward);
    }
    
    /**
     * Get reward entity by ID.
     * 
     * Internal method for other services that need the entity.
     */
    public Reward getRewardEntityById(Long id) {
        return findRewardOrThrow(id);
    }
    
    /**
     * Create a new reward.
     * 
     * Admin only.
     */
    @Transactional
    public RewardResponse createReward(CreateRewardRequest request) {
        log.info("Creating new reward: {}", request.name());
        
        Reward reward = Reward.builder()
                .name(request.name().trim())
                .description(request.description() != null ? request.description().trim() : null)
                .pointCost(request.pointCost())
                .quantity(request.quantity())
                .category(request.category().trim())
                .isActive(true)
                .build();
        
        Reward saved = rewardRepository.save(reward);
        log.info("Created reward with id: {}", saved.getId());
        
        return RewardResponse.from(saved);
    }
    
    /**
     * Update an existing reward.
     * 
     * Only updates fields that are provided (non-null).
     * Admin only.
     */
    @Transactional
    public RewardResponse updateReward(Long id, UpdateRewardRequest request) {
        log.info("Updating reward with id: {}", id);
        
        Reward reward = findRewardOrThrow(id);
        
        if (request.name() != null && !request.name().isBlank()) {
            reward.setName(request.name().trim());
        }
        if (request.description() != null) {
            reward.setDescription(request.description().trim());
        }
        if (request.pointCost() != null) {
            reward.setPointCost(request.pointCost());
        }
        if (request.quantity() != null) {
            reward.setQuantity(request.quantity());
        }
        if (request.category() != null && !request.category().isBlank()) {
            reward.setCategory(request.category().trim());
        }
        if (request.isActive() != null) {
            reward.setIsActive(request.isActive());
        }
        
        log.info("Updated reward with id: {}", id);
        return RewardResponse.from(reward);
    }
    
    /**
     * Soft delete a reward (mark as inactive).
     * 
     * Admin only.
     */
    @Transactional
    public void deleteReward(Long id) {
        log.info("Deleting (deactivating) reward with id: {}", id);
        
        Reward reward = findRewardOrThrow(id);
        reward.setIsActive(false);
        
        log.info("Deactivated reward with id: {}", id);
    }
    
    /**
     * Update reward stock.
     * 
     * Used when processing orders or adding inventory.
     */
    @Transactional
    public void decreaseStock(Long rewardId, int quantity) {
        log.debug("Decreasing stock for reward {} by {}", rewardId, quantity);
        
        Reward reward = findRewardOrThrow(rewardId);
        int newQuantity = reward.getQuantity() - quantity;
        
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Cannot decrease stock below zero");
        }
        
        reward.setQuantity(newQuantity);
    }
    
    /**
     * Increase reward stock (e.g., for order cancellation or restocking).
     */
    @Transactional
    public void increaseStock(Long rewardId, int quantity) {
        log.debug("Increasing stock for reward {} by {}", rewardId, quantity);
        
        Reward reward = findRewardOrThrow(rewardId);
        reward.setQuantity(reward.getQuantity() + quantity);
    }
    
    /**
     * Get rewards with low stock for admin alerts.
     */
    public List<RewardResponse> getLowStockRewards(int threshold) {
        log.debug("Fetching rewards with stock <= {}", threshold);
        return rewardRepository.findLowStockRewards(threshold)
                .stream()
                .map(RewardResponse::from)
                .toList();
    }
    
    // ========== Helper Methods ==========
    
    private Reward findRewardOrThrow(Long id) {
        return rewardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reward", id));
    }
}

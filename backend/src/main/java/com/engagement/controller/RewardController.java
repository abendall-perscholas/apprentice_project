package com.engagement.controller;

import com.engagement.dto.request.CreateRewardRequest;
import com.engagement.dto.request.UpdateRewardRequest;
import com.engagement.dto.response.RewardResponse;
import com.engagement.service.RewardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Reward management controller.
 * 
 * Endpoints:
 * - GET    /api/rewards             - List available rewards (all users)
 * - GET    /api/rewards/all         - List all rewards including inactive (ADMIN)
 * - GET    /api/rewards/affordable  - List rewards user can afford (EMPLOYEE)
 * - GET    /api/rewards/{id}        - Get reward details
 * - POST   /api/rewards             - Create new reward (ADMIN)
 * - PUT    /api/rewards/{id}        - Update reward (ADMIN)
 * - DELETE /api/rewards/{id}        - Deactivate reward (ADMIN)
 */
@RestController
@RequestMapping("/api/rewards")
@RequiredArgsConstructor
public class RewardController {
    
    private final RewardService rewardService;
    
    /**
     * Get all available rewards.
     * 
     * GET /api/rewards
     * Role: Any authenticated user
     * 
     * Returns rewards that are active and in stock.
     */
    @GetMapping
    public List<RewardResponse> getAvailableRewards() {
        return rewardService.getAllAvailableRewards();
    }
    
    /**
     * Get all rewards including inactive ones.
     * 
     * GET /api/rewards/all
     * Role: ADMIN only
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RewardResponse> getAllRewards() {
        return rewardService.getAllRewards();
    }
    
    /**
     * Get rewards affordable for current user.
     * 
     * GET /api/rewards/affordable
     * Role: EMPLOYEE only
     * 
     * Filters to rewards the user can afford based on their points balance.
     */
    @GetMapping("/affordable")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public List<RewardResponse> getAffordableRewards(@AuthenticationPrincipal Long userId) {
        return rewardService.getAffordableRewards(userId);
    }
    
    /**
     * Get rewards with low stock.
     * 
     * GET /api/rewards/low-stock?threshold=5
     * Role: ADMIN only
     */
    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RewardResponse> getLowStockRewards(
            @RequestParam(defaultValue = "5") int threshold) {
        return rewardService.getLowStockRewards(threshold);
    }
    
    /**
     * Get single reward details.
     * 
     * GET /api/rewards/{id}
     * Role: Any authenticated user
     */
    @GetMapping("/{id}")
    public RewardResponse getReward(@PathVariable Long id) {
        return rewardService.getRewardById(id);
    }
    
    /**
     * Create new reward.
     * 
     * POST /api/rewards
     * Role: ADMIN only
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RewardResponse> createReward(
            @Valid @RequestBody CreateRewardRequest request) {
        RewardResponse created = rewardService.createReward(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * Update existing reward.
     * 
     * PUT /api/rewards/{id}
     * Role: ADMIN only
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RewardResponse updateReward(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRewardRequest request) {
        return rewardService.updateReward(id, request);
    }
    
    /**
     * Delete (deactivate) reward.
     * 
     * DELETE /api/rewards/{id}
     * Role: ADMIN only
     * 
     * Soft delete - marks reward as inactive.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReward(@PathVariable Long id) {
        rewardService.deleteReward(id);
    }
}

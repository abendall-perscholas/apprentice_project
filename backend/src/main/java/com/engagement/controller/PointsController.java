package com.engagement.controller;

import com.engagement.dto.request.AwardPointsRequest;
import com.engagement.dto.response.PointsLedgerResponse;
import com.engagement.dto.response.UserResponse;
import com.engagement.model.entity.User;
import com.engagement.service.PointsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Points management controller.
 * 
 * Endpoints:
 * - POST /api/points/award       - Award points to employee (ADMIN)
 * - GET  /api/points/ledger      - Get current user's points history
 * - GET  /api/points/ledger/{id} - Get specific user's points history (ADMIN)
 * - GET  /api/points/total       - Get total points across all employees (ADMIN)
 */
@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {
    
    private final PointsService pointsService;
    
    /**
     * Award points to an employee.
     * 
     * POST /api/points/award
     * Role: ADMIN only
     * 
     * Request body:
     * {
     *   "userId": 5,
     *   "points": 500,
     *   "reason": "Outstanding performance on Q4 project"
     * }
     */
    @PostMapping("/award")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> awardPoints(
            @Valid @RequestBody AwardPointsRequest request,
            @AuthenticationPrincipal Long adminId) {
        User updated = pointsService.awardPoints(
                request.userId(),
                request.points(),
                request.reason(),
                adminId
        );
        return ResponseEntity.status(HttpStatus.OK).body(UserResponse.from(updated));
    }
    
    /**
     * Get current user's points history.
     * 
     * GET /api/points/ledger
     * Role: Any authenticated user
     */
    @GetMapping("/ledger")
    public List<PointsLedgerResponse> getMyPointsHistory(
            @AuthenticationPrincipal Long userId) {
        return pointsService.getPointsHistory(userId);
    }
    
    /**
     * Get specific user's points history.
     * 
     * GET /api/points/ledger/{userId}
     * Role: ADMIN only
     */
    @GetMapping("/ledger/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<PointsLedgerResponse> getUserPointsHistory(@PathVariable Long userId) {
        return pointsService.getPointsHistory(userId);
    }
    
    /**
     * Get total points awarded across all employees.
     * 
     * GET /api/points/total
     * Role: ADMIN only
     * 
     * Returns the sum of all employee point balances.
     */
    @GetMapping("/total")
    @PreAuthorize("hasRole('ADMIN')")
    public Long getTotalPoints() {
        return pointsService.getTotalPointsAwarded();
    }
}

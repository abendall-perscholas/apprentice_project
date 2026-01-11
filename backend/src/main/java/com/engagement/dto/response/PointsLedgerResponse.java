package com.engagement.dto.response;

import com.engagement.model.entity.PointsLedger;

import java.time.LocalDateTime;

/**
 * Points ledger entry response for transaction history.
 * 
 * Used by: GET /api/points/ledger
 */
public record PointsLedgerResponse(
    Long id,
    Long userId,
    String userName,
    int pointsChange,
    int balanceAfter,
    String transactionType,
    String reason,
    Long referenceId,
    String adminName,
    LocalDateTime createdAt
) {
    /**
     * Factory method to create PointsLedgerResponse from PointsLedger entity.
     */
    public static PointsLedgerResponse from(PointsLedger ledger) {
        return new PointsLedgerResponse(
            ledger.getId(),
            ledger.getUser().getId(),
            ledger.getUser().getFullName(),
            ledger.getPointsChange(),
            ledger.getBalanceAfter(),
            ledger.getTransactionType().name(),
            ledger.getReason(),
            ledger.getReferenceId(),
            ledger.getAdminUser() != null ? ledger.getAdminUser().getFullName() : null,
            ledger.getCreatedAt()
        );
    }
}

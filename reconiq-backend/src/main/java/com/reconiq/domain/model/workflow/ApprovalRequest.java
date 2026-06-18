package com.reconiq.domain.model.workflow;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * PHASE 11: Approval Request
 * Represents an approval request in the workflow
 */
@Getter
@Builder
public class ApprovalRequest {

    private final String approvalId;
    private final String requestedBy;
    private final String approver;
    private final ApprovalStatus status;
    private final String reason;
    private final LocalDateTime requestedAt;
    private final LocalDateTime respondedAt;
    private final String comments;
    private final String rejectionReason;

    public enum ApprovalStatus {
        PENDING,
        APPROVED,
        REJECTED,
        ESCALATED
    }

    public boolean isPending() {
        return status == ApprovalStatus.PENDING;
    }

    public boolean isApproved() {
        return status == ApprovalStatus.APPROVED;
    }
}


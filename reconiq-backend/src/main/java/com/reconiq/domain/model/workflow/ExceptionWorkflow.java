package com.reconiq.domain.model.workflow;

import com.reconiq.domain.valueobject.ExceptionId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * PHASE 11: Exception Resolution Workflow
 * Tracks the resolution process for exceptions
 */
@Getter
@Builder
public class ExceptionWorkflow {

    private final ExceptionId exceptionId;
    private final WorkflowStatus status;
    private final String assignedTo;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime dueDate;

    @Builder.Default
    private final List<WorkflowStep> steps = new ArrayList<>();

    @Builder.Default
    private final List<ApprovalRequest> approvals = new ArrayList<>();

    private final String priority; // LOW, MEDIUM, HIGH, CRITICAL
    private final Integer slaHoursRemaining;

    public enum WorkflowStatus {
        PENDING_ASSIGNMENT,
        ASSIGNED,
        IN_PROGRESS,
        PENDING_APPROVAL,
        APPROVED,
        REJECTED,
        RESOLVED,
        CLOSED
    }

    public boolean isOverdue() {
        return dueDate != null && LocalDateTime.now().isAfter(dueDate);
    }

    public boolean requiresApproval() {
        return priority.equals("CRITICAL") || priority.equals("HIGH");
    }

    public int getProgress() {
        if (steps.isEmpty()) return 0;
        long completedSteps = steps.stream().filter(WorkflowStep::isCompleted).count();
        return (int) ((completedSteps * 100) / steps.size());
    }
}


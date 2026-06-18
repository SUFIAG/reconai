package com.reconiq.domain.model.workflow;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * PHASE 11: Workflow Step
 * Represents a single step in the resolution workflow
 */
@Getter
@Builder
public class WorkflowStep {

    private final String stepId;
    private final String stepName;
    private final String description;
    private final StepType type;
    private final StepStatus status;
    private final String assignedTo;
    private final LocalDateTime createdAt;
    private final LocalDateTime completedAt;
    private final String notes;

    public enum StepType {
        INVESTIGATION,
        VERIFICATION,
        CORRECTION,
        APPROVAL,
        DOCUMENTATION,
        NOTIFICATION
    }

    public enum StepStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        SKIPPED,
        FAILED
    }

    public boolean isCompleted() {
        return status == StepStatus.COMPLETED;
    }

    public boolean isPending() {
        return status == StepStatus.PENDING;
    }
}


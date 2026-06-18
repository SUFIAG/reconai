package com.reconiq.domain.service;

import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.model.workflow.ApprovalRequest;
import com.reconiq.domain.model.workflow.ExceptionWorkflow;
import com.reconiq.domain.model.workflow.WorkflowStep;
import com.reconiq.domain.valueobject.ExceptionId;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * PHASE 11: Workflow Management Service
 * Orchestrates exception resolution workflows
 * PURE DOMAIN SERVICE
 */
@Slf4j
public class WorkflowService {

    /**
     * Create a new workflow for an exception
     */
    public ExceptionWorkflow createWorkflow(ReconciliationException exception) {
        log.info("Creating workflow for exception: {}", exception.getId().getValue());

        String priority = mapSeverityToPriority(exception.getSeverity());
        int slaHours = calculateSlaHours(exception.getSeverity());
        LocalDateTime dueDate = LocalDateTime.now().plusHours(slaHours);

        List<WorkflowStep> steps = generateWorkflowSteps(exception);
        List<ApprovalRequest> approvals = new ArrayList<>();

        // High and Critical exceptions require approval
        if (exception.getSeverity() == ExceptionSeverity.HIGH ||
            exception.getSeverity() == ExceptionSeverity.CRITICAL) {
            approvals.add(createApprovalRequest("Finance Manager"));
        }

        return ExceptionWorkflow.builder()
                .exceptionId(exception.getId())
                .status(ExceptionWorkflow.WorkflowStatus.PENDING_ASSIGNMENT)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .dueDate(dueDate)
                .priority(priority)
                .slaHoursRemaining(slaHours)
                .steps(steps)
                .approvals(approvals)
                .build();
    }

    /**
     * Assign workflow to a user
     */
    public ExceptionWorkflow assignWorkflow(ExceptionWorkflow workflow, String assignee) {
        log.info("Assigning workflow {} to {}", workflow.getExceptionId().getValue(), assignee);

        return ExceptionWorkflow.builder()
                .exceptionId(workflow.getExceptionId())
                .status(ExceptionWorkflow.WorkflowStatus.ASSIGNED)
                .assignedTo(assignee)
                .createdAt(workflow.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .dueDate(workflow.getDueDate())
                .priority(workflow.getPriority())
                .slaHoursRemaining(workflow.getSlaHoursRemaining())
                .steps(workflow.getSteps())
                .approvals(workflow.getApprovals())
                .build();
    }

    /**
     * Start working on the workflow
     */
    public ExceptionWorkflow startWork(ExceptionWorkflow workflow) {
        log.info("Starting work on workflow: {}", workflow.getExceptionId().getValue());

        return ExceptionWorkflow.builder()
                .exceptionId(workflow.getExceptionId())
                .status(ExceptionWorkflow.WorkflowStatus.IN_PROGRESS)
                .assignedTo(workflow.getAssignedTo())
                .createdAt(workflow.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .dueDate(workflow.getDueDate())
                .priority(workflow.getPriority())
                .slaHoursRemaining(workflow.getSlaHoursRemaining())
                .steps(workflow.getSteps())
                .approvals(workflow.getApprovals())
                .build();
    }

    /**
     * Complete a workflow step
     */
    public WorkflowStep completeStep(WorkflowStep step, String notes) {
        log.info("Completing workflow step: {}", step.getStepName());

        return WorkflowStep.builder()
                .stepId(step.getStepId())
                .stepName(step.getStepName())
                .description(step.getDescription())
                .type(step.getType())
                .status(WorkflowStep.StepStatus.COMPLETED)
                .assignedTo(step.getAssignedTo())
                .createdAt(step.getCreatedAt())
                .completedAt(LocalDateTime.now())
                .notes(notes)
                .build();
    }

    /**
     * Request approval for workflow
     */
    public ExceptionWorkflow requestApproval(ExceptionWorkflow workflow) {
        log.info("Requesting approval for workflow: {}", workflow.getExceptionId().getValue());

        return ExceptionWorkflow.builder()
                .exceptionId(workflow.getExceptionId())
                .status(ExceptionWorkflow.WorkflowStatus.PENDING_APPROVAL)
                .assignedTo(workflow.getAssignedTo())
                .createdAt(workflow.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .dueDate(workflow.getDueDate())
                .priority(workflow.getPriority())
                .slaHoursRemaining(workflow.getSlaHoursRemaining())
                .steps(workflow.getSteps())
                .approvals(workflow.getApprovals())
                .build();
    }

    /**
     * Approve workflow
     */
    public ApprovalRequest approveRequest(ApprovalRequest request, String comments) {
        log.info("Approving request: {}", request.getApprovalId());

        return ApprovalRequest.builder()
                .approvalId(request.getApprovalId())
                .requestedBy(request.getRequestedBy())
                .approver(request.getApprover())
                .status(ApprovalRequest.ApprovalStatus.APPROVED)
                .reason(request.getReason())
                .requestedAt(request.getRequestedAt())
                .respondedAt(LocalDateTime.now())
                .comments(comments)
                .build();
    }

    /**
     * Reject workflow
     */
    public ApprovalRequest rejectRequest(ApprovalRequest request, String rejectionReason) {
        log.info("Rejecting request: {}", request.getApprovalId());

        return ApprovalRequest.builder()
                .approvalId(request.getApprovalId())
                .requestedBy(request.getRequestedBy())
                .approver(request.getApprover())
                .status(ApprovalRequest.ApprovalStatus.REJECTED)
                .reason(request.getReason())
                .requestedAt(request.getRequestedAt())
                .respondedAt(LocalDateTime.now())
                .rejectionReason(rejectionReason)
                .build();
    }

    /**
     * Mark workflow as resolved
     */
    public ExceptionWorkflow resolveWorkflow(ExceptionWorkflow workflow) {
        log.info("Resolving workflow: {}", workflow.getExceptionId().getValue());

        return ExceptionWorkflow.builder()
                .exceptionId(workflow.getExceptionId())
                .status(ExceptionWorkflow.WorkflowStatus.RESOLVED)
                .assignedTo(workflow.getAssignedTo())
                .createdAt(workflow.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .dueDate(workflow.getDueDate())
                .priority(workflow.getPriority())
                .slaHoursRemaining(0)
                .steps(workflow.getSteps())
                .approvals(workflow.getApprovals())
                .build();
    }

    // ========== Private Helper Methods ==========

    private String mapSeverityToPriority(ExceptionSeverity severity) {
        return switch (severity) {
            case CRITICAL -> "CRITICAL";
            case HIGH -> "HIGH";
            case MEDIUM -> "MEDIUM";
            case LOW -> "LOW";
        };
    }

    private int calculateSlaHours(ExceptionSeverity severity) {
        return switch (severity) {
            case CRITICAL -> 4;   // 4 hours
            case HIGH -> 24;      // 24 hours (1 day)
            case MEDIUM -> 72;    // 72 hours (3 days)
            case LOW -> 168;      // 168 hours (7 days)
        };
    }

    private List<WorkflowStep> generateWorkflowSteps(ReconciliationException exception) {
        List<WorkflowStep> steps = new ArrayList<>();

        // Step 1: Investigation
        steps.add(WorkflowStep.builder()
                .stepId(UUID.randomUUID().toString())
                .stepName("Investigate Exception")
                .description("Analyze the exception and identify root cause")
                .type(WorkflowStep.StepType.INVESTIGATION)
                .status(WorkflowStep.StepStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build());

        // Step 2: Verification
        steps.add(WorkflowStep.builder()
                .stepId(UUID.randomUUID().toString())
                .stepName("Verify Data")
                .description("Verify transaction data in source systems")
                .type(WorkflowStep.StepType.VERIFICATION)
                .status(WorkflowStep.StepStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build());

        // Step 3: Correction (if needed)
        if (exception.getSeverity() != ExceptionSeverity.LOW) {
            steps.add(WorkflowStep.builder()
                    .stepId(UUID.randomUUID().toString())
                    .stepName("Apply Correction")
                    .description("Apply necessary corrections to resolve the exception")
                    .type(WorkflowStep.StepType.CORRECTION)
                    .status(WorkflowStep.StepStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build());
        }

        // Step 4: Documentation
        steps.add(WorkflowStep.builder()
                .stepId(UUID.randomUUID().toString())
                .stepName("Document Resolution")
                .description("Document the resolution and lessons learned")
                .type(WorkflowStep.StepType.DOCUMENTATION)
                .status(WorkflowStep.StepStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build());

        return steps;
    }

    private ApprovalRequest createApprovalRequest(String approver) {
        return ApprovalRequest.builder()
                .approvalId(UUID.randomUUID().toString())
                .approver(approver)
                .status(ApprovalRequest.ApprovalStatus.PENDING)
                .reason("Exception resolution requires management approval")
                .requestedAt(LocalDateTime.now())
                .build();
    }
}


package com.reconiq.adapters.input.rest.controller;

import com.reconiq.application.dto.ReconciliationJobDTO;
import com.reconiq.application.mapper.ReconciliationJobMapper;
import com.reconiq.application.service.ReconciliationJobProcessor;
import com.reconiq.domain.enums.ReconciliationJobStatus;
import com.reconiq.domain.exception.ReconciliationJobNotFoundException;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import com.reconiq.ports.output.ReconciliationJobRepositoryPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * PHASE 7: Reconciliation Job REST Controller
 * Uses MapStruct for clean mapping
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Tag(name = "Reconciliation Jobs", description = "Job management operations")
public class ReconciliationJobController {

    private final ReconciliationJobRepositoryPort jobRepositoryPort;
    private final ReconciliationJobMapper jobMapper;  // MapStruct mapper
    private final ReconciliationJobProcessor jobProcessor;  // Matching engine integration

    @GetMapping("/{id}")
    @Operation(summary = "Get job by ID", description = "Retrieve a reconciliation job by ID")
    public ResponseEntity<ReconciliationJobDTO> getJobById(
            @PathVariable @NotBlank String id
    ) {
        log.debug("Get job by ID: {}", id);

        ReconciliationJob job = jobRepositoryPort.findById(ReconciliationJobId.of(id))
                .orElseThrow(() -> new RuntimeException("Job not found: " + id));

        ReconciliationJobDTO dto = jobMapper.toDTO(job);

        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @Operation(summary = "Get all jobs", description = "Get paginated list of reconciliation jobs")
    public ResponseEntity<Page<ReconciliationJobDTO>> getAllJobs(
            @RequestParam(required = false) ReconciliationJobStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.debug("Get all jobs - status: {}", status);

        Page<ReconciliationJob> jobsPage;

        if (status != null) {
            jobsPage = jobRepositoryPort.findByStatus(status, pageable);
        } else {
            jobsPage = jobRepositoryPort.findAll(pageable);
        }

        Page<ReconciliationJobDTO> dtoPage = jobsPage.map(jobMapper::toDTO);

        return ResponseEntity.ok(dtoPage);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get jobs by user", description = "Get jobs uploaded by a specific user")
    public ResponseEntity<List<ReconciliationJobDTO>> getJobsByUser(
            @PathVariable @NotBlank String userId
    ) {
        log.debug("Get jobs by user: {}", userId);

        List<ReconciliationJob> jobs = jobRepositoryPort.findByUploadedBy(userId);
        List<ReconciliationJobDTO> dtos = jobs.stream()
                .map(jobMapper::toDTO)
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get job statistics", description = "Get job counts by status")
    public ResponseEntity<JobStatistics> getStatistics() {
        log.debug("Get job statistics");

        long totalPending = jobRepositoryPort.countByStatus(ReconciliationJobStatus.PENDING);
        long totalProcessing = jobRepositoryPort.countByStatus(ReconciliationJobStatus.PROCESSING);
        long totalCompleted = jobRepositoryPort.countByStatus(ReconciliationJobStatus.COMPLETED);
        long totalFailed = jobRepositoryPort.countByStatus(ReconciliationJobStatus.FAILED);

        JobStatistics stats = new JobStatistics(
                totalPending,
                totalProcessing,
                totalCompleted,
                totalFailed,
                totalPending + totalProcessing + totalCompleted + totalFailed
        );

        return ResponseEntity.ok(stats);
    }

    @PostMapping("/{id}/start")
    @Operation(summary = "Start reconciliation job", description = "Start processing a reconciliation job with matching engine")
    public ResponseEntity<ReconciliationJobDTO> startJob(
            @PathVariable @NotBlank String id
    ) {
        log.info("Starting reconciliation job: {}", id);

        // Find the job
        ReconciliationJob job = jobRepositoryPort.findById(ReconciliationJobId.of(id))
                .orElseThrow(() -> new RuntimeException("Job not found: " + id));

        // Start async processing
        CompletableFuture<Void> future = jobProcessor.processJobAsync(job);

        log.info("Job {} started asynchronously", id);

        // Return updated job DTO
        ReconciliationJobDTO dto = jobMapper.toDTO(job);
        return ResponseEntity.accepted().body(dto);
    }

    @PostMapping("/{id}/retry")
    @Operation(summary = "Retry failed job", description = "Retry a failed reconciliation job")
    public ResponseEntity<ReconciliationJobDTO> retryJob(
            @PathVariable @NotBlank String id
    ) {
        log.info("Retrying reconciliation job: {}", id);

        // Find the job
        ReconciliationJobId jobId = ReconciliationJobId.of(id);
        ReconciliationJob job = jobRepositoryPort.findById(jobId)
                .orElseThrow(() -> new ReconciliationJobNotFoundException(jobId));

        // Verify job can be retried
        if (job.getStatus() != ReconciliationJobStatus.FAILED) {
            throw new IllegalArgumentException("Only failed jobs can be retried");
        }

        // Start async processing
        CompletableFuture<Void> future = jobProcessor.processJobAsync(job);

        log.info("Job {} retry started asynchronously", id);

        // Return updated job DTO
        ReconciliationJobDTO dto = jobMapper.toDTO(job);
        return ResponseEntity.accepted().body(dto);
    }

    public record JobStatistics(
            long pending,
            long processing,
            long completed,
            long failed,
            long total
    ) {}
}
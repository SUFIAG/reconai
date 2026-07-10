package com.reconiq.adapters.input.rest.controller;

import com.reconiq.application.dto.ReconciliationExceptionDTO;
import com.reconiq.application.mapper.ReconciliationExceptionMapper;
import com.reconiq.application.service.ExceptionManagementService;
import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.valueobject.ExceptionId;
import com.reconiq.ports.input.ExceptionManagementUseCase;
import com.reconiq.ports.output.ReconciliationExceptionRepositoryPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/exceptions")
@RequiredArgsConstructor
@Tag(name = "Exceptions", description = "Exception management operations")
public class ExceptionController {

    private final ReconciliationExceptionRepositoryPort exceptionRepository;
    private final ReconciliationExceptionMapper exceptionMapper;
    private final ExceptionManagementUseCase exceptionManagementUseCase;
    private final ExceptionManagementService exceptionManagementService;

    @GetMapping
    @Operation(summary = "Get all exceptions", description = "Get paginated list of reconciliation exceptions")
    public ResponseEntity<Page<ReconciliationExceptionDTO>> getAllExceptions(
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.debug("Get exceptions - severity: {}, search: {}", severity, search);

        // Get all open exceptions by default
        List<ReconciliationException> allExceptions;
        if (severity != null && !severity.isEmpty()) {
            try {
                ExceptionSeverity sev = ExceptionSeverity.valueOf(severity);
                allExceptions = exceptionRepository.findBySeverity(sev);
            } catch (IllegalArgumentException e) {
                allExceptions = exceptionRepository.findOpen();
            }
        } else {
            allExceptions = exceptionRepository.findOpen();
        }

        // Convert to DTOs
        List<ReconciliationExceptionDTO> dtos = allExceptions.stream()
                .map(exceptionMapper::toDTO)
                .toList();

        // Create page
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), dtos.size());
        List<ReconciliationExceptionDTO> pageContent = dtos.subList(start, end);
        Page<ReconciliationExceptionDTO> page = new PageImpl<>(pageContent, pageable, dtos.size());

        return ResponseEntity.ok(page);
    }

    @PutMapping("/{id}/resolve")
    @Operation(summary = "Resolve exception", description = "Mark an exception as resolved")
    public ResponseEntity<Void> resolveException(
            @PathVariable @NotBlank String id,
            @RequestBody(required = false) ResolutionRequest request,
            Authentication authentication
    ) {
        log.info("Resolving exception: {} with notes: {}", id, request != null ? request.notes() : "");

        String resolvedBy = authentication != null ? authentication.getName() : "system";
        exceptionManagementUseCase.resolveException(
                ExceptionId.of(id),
                request != null ? request.notes() : "Resolved",
                resolvedBy
        );

        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/ignore")
    @Operation(summary = "Ignore exception", description = "Mark an exception as ignored")
    public ResponseEntity<Void> ignoreException(
            @PathVariable @NotBlank String id,
            Authentication authentication
    ) {
        log.info("Ignoring exception: {}", id);

        String dismissedBy = authentication != null ? authentication.getName() : "system";
        exceptionManagementUseCase.dismissException(
                ExceptionId.of(id),
                "Dismissed by user",
                dismissedBy
        );

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/comment")
    @Operation(summary = "Add comment", description = "Add a comment to an exception (DEPRECATED: Use /comments endpoint)")
    @Deprecated
    public ResponseEntity<Void> addComment(
            @PathVariable @NotBlank String id,
            @RequestBody CommentRequest request,
            Authentication authentication
    ) {
        log.info("Adding comment to exception: {} - {}", id, request.comment());
        log.warn("DEPRECATED: Use POST /api/v1/exceptions/{id}/comments instead");

        String commentedBy = authentication != null ? authentication.getName() : "system";
        exceptionManagementService.addComment(
                ExceptionId.of(id),
                request.comment(),
                commentedBy
        );

        return ResponseEntity.ok().build();
    }

    @PutMapping("/bulk-resolve")
    @Operation(summary = "Bulk resolve", description = "Resolve multiple exceptions at once")
    public ResponseEntity<BulkOperationResponse> bulkResolve(
            @RequestBody BulkResolveRequest request,
            Authentication authentication
    ) {
        log.info("Bulk resolving {} exceptions", request.ids().size());

        String resolvedBy = authentication != null ? authentication.getName() : "system";
        ExceptionManagementService.BulkOperationResult result = exceptionManagementService.bulkResolve(
                request.ids(),
                request.notes(),
                resolvedBy
        );

        return ResponseEntity.ok(new BulkOperationResponse(result.successCount(), result.failedCount()));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get exception statistics", description = "Get exception counts and metrics")
    public ResponseEntity<ExceptionStatistics> getStatistics() {
        log.debug("Get exception statistics");

        long totalExceptions = exceptionRepository.countAll();
        long criticalCount = exceptionRepository.countBySeverity(ExceptionSeverity.CRITICAL);
        long highCount = exceptionRepository.countBySeverity(ExceptionSeverity.HIGH);
        long openCount = exceptionRepository.countByStatus(ExceptionStatus.OPEN);
        long resolvedCount = exceptionRepository.countByStatus(ExceptionStatus.RESOLVED);

        ExceptionStatistics stats = new ExceptionStatistics(
            totalExceptions,
            criticalCount,
            highCount,
            openCount,
            resolvedCount
        );

        return ResponseEntity.ok(stats);
    }

    public record ResolutionRequest(String notes) {}
    public record CommentRequest(String comment) {}
    public record BulkResolveRequest(List<String> ids, String notes) {}
    public record BulkOperationResponse(int success, int failed) {}
    public record ExceptionStatistics(long total, long critical, long high, long open, long resolved) {}
}


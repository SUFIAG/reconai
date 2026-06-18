// File: src/main/java/com/reconiq/adapters/input/rest/controller/DashboardController.java
package com.reconiq.adapters.input.rest.controller;

import com.reconiq.ports.input.DashboardQueryUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard and analytics endpoints")
public class DashboardController {

    private final DashboardQueryUseCase dashboardQueryUseCase;

    @GetMapping("/metrics")
    @Operation(summary = "Get dashboard metrics", description = "Get comprehensive dashboard statistics")
    public ResponseEntity<DashboardQueryUseCase.DashboardMetrics> getMetrics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        log.info("Dashboard metrics request - startDate: {}, endDate: {}", startDate, endDate);

        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        DashboardQueryUseCase.DashboardMetrics metrics = dashboardQueryUseCase.getMetrics(startDate, endDate);
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/jobs/recent")
    @Operation(summary = "Get recent jobs", description = "Get recent reconciliation jobs")
    public ResponseEntity<List<DashboardQueryUseCase.JobSummary>> getRecentJobs(
            @RequestParam(required = false, defaultValue = "10") int limit
    ) {
        log.info("Recent jobs request - limit: {}", limit);
        List<DashboardQueryUseCase.JobSummary> jobs = dashboardQueryUseCase.getRecentJobs(limit);
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/financial")
    @Operation(summary = "Get financial summary", description = "Get financial summary statistics")
    public ResponseEntity<DashboardQueryUseCase.FinancialSummary> getFinancialSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        log.info("Financial summary request - startDate: {}, endDate: {}", startDate, endDate);

        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        DashboardQueryUseCase.FinancialSummary summary = dashboardQueryUseCase.getFinancialSummary(startDate, endDate);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/trends")
    @Operation(summary = "Get transaction trends", description = "Get daily transaction trends for charts")
    public ResponseEntity<List<DashboardQueryUseCase.DailyTrend>> getTransactionTrends(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        log.info("Transaction trends request - startDate: {}, endDate: {}", startDate, endDate);

        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        List<DashboardQueryUseCase.DailyTrend> trends = dashboardQueryUseCase.getTransactionTrends(startDate, endDate);
        return ResponseEntity.ok(trends);
    }

    @GetMapping("/exceptions/by-type")
    @Operation(summary = "Get exceptions by type", description = "Get exception counts grouped by type")
    public ResponseEntity<List<DashboardQueryUseCase.ExceptionByType>> getExceptionsByType(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        log.info("Exceptions by type request - startDate: {}, endDate: {}", startDate, endDate);

        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        List<DashboardQueryUseCase.ExceptionByType> exceptions = dashboardQueryUseCase.getExceptionsByType(startDate, endDate);
        return ResponseEntity.ok(exceptions);
    }
}
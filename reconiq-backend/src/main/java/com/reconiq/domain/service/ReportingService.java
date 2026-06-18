package com.reconiq.domain.service;

import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.enums.ReconciliationJobStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * PHASE 11: Reporting Service
 * Generates various reports and analytics
 * PURE DOMAIN SERVICE
 */
@Slf4j
public class ReportingService {

    /**
     * Generate comprehensive reconciliation report
     */
    public ReconciliationReport generateReconciliationReport(
            List<ReconciliationJob> jobs,
            List<ReconciliationException> exceptions,
            LocalDate startDate,
            LocalDate endDate) {

        log.info("Generating reconciliation report for period: {} to {}", startDate, endDate);

        // Calculate summary statistics
        long totalJobs = jobs.size();
        long completedJobs = jobs.stream()
                .filter(ReconciliationJob::isCompleted)
                .count();
        long failedJobs = jobs.stream()
                .filter(ReconciliationJob::isFailed)
                .count();

        int totalTransactions = jobs.stream()
                .mapToInt(j -> j.getTotalRecords() != null ? j.getTotalRecords() : 0)
                .sum();

        int matchedTransactions = jobs.stream()
                .mapToInt(j -> j.getMatchedRecords() != null ? j.getMatchedRecords() : 0)
                .sum();

        int unmatchedTransactions = jobs.stream()
                .mapToInt(j -> j.getUnmatchedRecords() != null ? j.getUnmatchedRecords() : 0)
                .sum();

        double matchRate = totalTransactions > 0
                ? (double) matchedTransactions / totalTransactions * 100
                : 0.0;

        // Exception statistics
        Map<ExceptionSeverity, Long> exceptionsBySeverity = exceptions.stream()
                .collect(Collectors.groupingBy(
                        ReconciliationException::getSeverity,
                        Collectors.counting()
                ));

        Map<ExceptionStatus, Long> exceptionsByStatus = exceptions.stream()
                .collect(Collectors.groupingBy(
                        ReconciliationException::getStatus,
                        Collectors.counting()
                ));

        BigDecimal totalFinancialImpact = exceptions.stream()
                .map(ReconciliationException::getFinancialImpact)
                .filter(java.util.Objects::nonNull)
                .map(money -> money.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ReconciliationReport.builder()
                .reportGeneratedAt(LocalDateTime.now())
                .periodStart(startDate)
                .periodEnd(endDate)
                .totalJobs(totalJobs)
                .completedJobs(completedJobs)
                .failedJobs(failedJobs)
                .totalTransactions(totalTransactions)
                .matchedTransactions(matchedTransactions)
                .unmatchedTransactions(unmatchedTransactions)
                .matchRate(BigDecimal.valueOf(matchRate).setScale(2, RoundingMode.HALF_UP))
                .totalExceptions(exceptions.size())
                .exceptionsBySeverity(exceptionsBySeverity)
                .exceptionsByStatus(exceptionsByStatus)
                .totalFinancialImpact(totalFinancialImpact)
                .build();
    }

    /**
     * Generate exception aging report
     */
    public ExceptionAgingReport generateAgingReport(List<ReconciliationException> exceptions) {
        log.info("Generating exception aging report");

        LocalDateTime now = LocalDateTime.now();

        long lessThan24Hours = exceptions.stream()
                .filter(e -> e.getDetectedAt().isAfter(now.minusHours(24)))
                .count();

        long between1And3Days = exceptions.stream()
                .filter(e -> e.getDetectedAt().isBefore(now.minusHours(24))
                        && e.getDetectedAt().isAfter(now.minusDays(3)))
                .count();

        long between3And7Days = exceptions.stream()
                .filter(e -> e.getDetectedAt().isBefore(now.minusDays(3))
                        && e.getDetectedAt().isAfter(now.minusDays(7)))
                .count();

        long moreThan7Days = exceptions.stream()
                .filter(e -> e.getDetectedAt().isBefore(now.minusDays(7)))
                .count();

        double averageAgeInHours = exceptions.stream()
                .mapToLong(e -> java.time.Duration.between(e.getDetectedAt(), now).toHours())
                .average()
                .orElse(0.0);

        return ExceptionAgingReport.builder()
                .reportGeneratedAt(LocalDateTime.now())
                .totalExceptions(exceptions.size())
                .lessThan24Hours(lessThan24Hours)
                .between1And3Days(between1And3Days)
                .between3And7Days(between3And7Days)
                .moreThan7Days(moreThan7Days)
                .averageAgeInHours(averageAgeInHours)
                .build();
    }

    /**
     * Generate SLA compliance report
     */
    public SLAComplianceReport generateSLAReport(List<ReconciliationException> exceptions) {
        log.info("Generating SLA compliance report");

        long totalExceptions = exceptions.size();

        // Calculate SLA compliance
        long resolvedWithinSLA = exceptions.stream()
                .filter(e -> e.getStatus() == ExceptionStatus.RESOLVED)
                .filter(this::isResolvedWithinSLA)
                .count();

        long resolvedBreachedSLA = exceptions.stream()
                .filter(e -> e.getStatus() == ExceptionStatus.RESOLVED)
                .filter(e -> !isResolvedWithinSLA(e))
                .count();

        long openBreachedSLA = exceptions.stream()
                .filter(e -> e.getStatus() != ExceptionStatus.RESOLVED)
                .filter(this::isBreachedSLA)
                .count();

        double complianceRate = totalExceptions > 0
                ? (double) resolvedWithinSLA / totalExceptions * 100
                : 0.0;

        return SLAComplianceReport.builder()
                .reportGeneratedAt(LocalDateTime.now())
                .totalExceptions(totalExceptions)
                .resolvedWithinSLA(resolvedWithinSLA)
                .resolvedBreachedSLA(resolvedBreachedSLA)
                .openBreachedSLA(openBreachedSLA)
                .complianceRate(BigDecimal.valueOf(complianceRate).setScale(2, RoundingMode.HALF_UP))
                .build();
    }

    // ========== Private Helper Methods ==========

    private boolean isResolvedWithinSLA(ReconciliationException exception) {
        if (exception.getResolvedAt() == null) return false;

        int slaHours = switch (exception.getSeverity()) {
            case CRITICAL -> 4;
            case HIGH -> 24;
            case MEDIUM -> 72;
            case LOW -> 168;
        };

        LocalDateTime slaDeadline = exception.getDetectedAt().plusHours(slaHours);
        return exception.getResolvedAt().isBefore(slaDeadline);
    }

    private boolean isBreachedSLA(ReconciliationException exception) {
        int slaHours = switch (exception.getSeverity()) {
            case CRITICAL -> 4;
            case HIGH -> 24;
            case MEDIUM -> 72;
            case LOW -> 168;
        };

        LocalDateTime slaDeadline = exception.getDetectedAt().plusHours(slaHours);
        return LocalDateTime.now().isAfter(slaDeadline);
    }

    // ========== Report DTOs ==========

    @Getter
    @Builder
    public static class ReconciliationReport {
        private final LocalDateTime reportGeneratedAt;
        private final LocalDate periodStart;
        private final LocalDate periodEnd;
        private final Long totalJobs;
        private final Long completedJobs;
        private final Long failedJobs;
        private final Integer totalTransactions;
        private final Integer matchedTransactions;
        private final Integer unmatchedTransactions;
        private final BigDecimal matchRate;
        private final Integer totalExceptions;
        private final Map<ExceptionSeverity, Long> exceptionsBySeverity;
        private final Map<ExceptionStatus, Long> exceptionsByStatus;
        private final BigDecimal totalFinancialImpact;
    }

    @Getter
    @Builder
    public static class ExceptionAgingReport {
        private final LocalDateTime reportGeneratedAt;
        private final Integer totalExceptions;
        private final Long lessThan24Hours;
        private final Long between1And3Days;
        private final Long between3And7Days;
        private final Long moreThan7Days;
        private final Double averageAgeInHours;
    }

    @Getter
    @Builder
    public static class SLAComplianceReport {
        private final LocalDateTime reportGeneratedAt;
        private final Long totalExceptions;
        private final Long resolvedWithinSLA;
        private final Long resolvedBreachedSLA;
        private final Long openBreachedSLA;
        private final BigDecimal complianceRate;
    }
}


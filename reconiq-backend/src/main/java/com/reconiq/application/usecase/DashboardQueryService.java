package com.reconiq.application.usecase;

import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ReconciliationJobStatus;
import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.ports.input.DashboardQueryUseCase;
import com.reconiq.ports.output.ReconciliationExceptionRepositoryPort;
import com.reconiq.ports.output.ReconciliationJobRepositoryPort;
import com.reconiq.ports.output.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardQueryService implements DashboardQueryUseCase {

    private final TransactionRepositoryPort transactionRepository;
    private final ReconciliationJobRepositoryPort jobRepository;
    private final ReconciliationExceptionRepositoryPort exceptionRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardMetrics getMetrics(LocalDate startDate, LocalDate endDate) {
        log.info("Getting dashboard metrics for period {} to {}", startDate, endDate);

        long totalTransactions = transactionRepository.countByStatus(TransactionStatus.PENDING)
                + transactionRepository.countByStatus(TransactionStatus.MATCHED)
                + transactionRepository.countByStatus(TransactionStatus.UNMATCHED)
                + transactionRepository.countByStatus(TransactionStatus.EXCEPTION);

        long matchedTransactions = transactionRepository.countByStatus(TransactionStatus.MATCHED);
        long unmatchedTransactions = transactionRepository.countByStatus(TransactionStatus.UNMATCHED);
        long exceptionsCount = transactionRepository.countByStatus(TransactionStatus.EXCEPTION);

        double matchRate = totalTransactions > 0
                ? (double) matchedTransactions / totalTransactions * 100
                : 0.0;

        double exceptionRate = totalTransactions > 0
                ? (double) exceptionsCount / totalTransactions * 100
                : 0.0;

        long criticalExceptions = exceptionRepository.countBySeverity(ExceptionSeverity.CRITICAL);

        BigDecimal totalVolume = exceptionRepository.calculateTotalFinancialImpact();
        String totalVolumeStr = totalVolume != null ? totalVolume.toPlainString() : "0.00";

        return new DashboardMetrics(
                totalTransactions,
                matchedTransactions,
                unmatchedTransactions,
                exceptionsCount,
                BigDecimal.valueOf(matchRate).setScale(2, RoundingMode.HALF_UP).doubleValue(),
                BigDecimal.valueOf(exceptionRate).setScale(2, RoundingMode.HALF_UP).doubleValue(),
                criticalExceptions,
                totalVolumeStr,
                "USD" // Default currency, should be configurable
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobSummary> getRecentJobs(int limit) {
        log.info("Getting {} recent jobs", limit);

        List<ReconciliationJob> recentJobs = jobRepository.findRecent(limit);
        List<JobSummary> summaries = new ArrayList<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (ReconciliationJob job : recentJobs) {
            double matchRate = job.getTotalRecords() != null && job.getTotalRecords() > 0
                    ? (double) job.getMatchedRecords() / job.getTotalRecords() * 100
                    : 0.0;

            String startedAt = job.getStartedAt() != null
                    ? job.getStartedAt().format(formatter)
                    : "";

            String completedAt = job.getCompletedAt() != null
                    ? job.getCompletedAt().format(formatter)
                    : "";

            summaries.add(new JobSummary(
                    job.getId().getValue(),
                    job.getFileName(),
                    job.getStatus().name(),
                    job.getTotalRecords() != null ? job.getTotalRecords() : 0,
                    BigDecimal.valueOf(matchRate).setScale(2, RoundingMode.HALF_UP).doubleValue(),
                    startedAt,
                    completedAt
            ));
        }

        return summaries;
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialSummary getFinancialSummary(LocalDate startDate, LocalDate endDate) {
        log.info("Getting financial summary for period {} to {}", startDate, endDate);

        // Get total financial impact
        BigDecimal totalImpact = exceptionRepository.calculateTotalFinancialImpact();

        // Get exception statistics by severity
        List<AmountBySeverity> exceptionsByImpact = new ArrayList<>();

        for (ExceptionSeverity severity : ExceptionSeverity.values()) {
            long count = exceptionRepository.countBySeverity(severity);
            if (count > 0) {
                // In a real implementation, we'd calculate the actual total for this severity
                exceptionsByImpact.add(new AmountBySeverity(
                        severity.name(),
                        "0.00", // Would need a specific query to get this
                        (int) count
                ));
            }
        }

        String totalImpactStr = totalImpact != null ? totalImpact.toPlainString() : "0.00";

        return new FinancialSummary(
                totalImpactStr, // totalProcessed
                "0.00", // totalMatched - would need specific query
                "0.00", // totalUnmatched - would need specific query
                totalImpactStr, // totalExceptions
                "USD", // Default currency
                exceptionsByImpact
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<DailyTrend> getTransactionTrends(LocalDate startDate, LocalDate endDate) {
        log.info("Getting transaction trends for period {} to {}", startDate, endDate);

        List<DailyTrend> trends = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Generate daily trends for the date range
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            // In a real implementation, we'd query transactions by date
            // For now, we'll use aggregate counts and distribute them
            long totalForDay = transactionRepository.countByStatus(TransactionStatus.MATCHED) / 30; // Approximate
            long matchedForDay = transactionRepository.countByStatus(TransactionStatus.MATCHED) / 30;
            long unmatchedForDay = transactionRepository.countByStatus(TransactionStatus.UNMATCHED) / 30;
            long exceptionsForDay = transactionRepository.countByStatus(TransactionStatus.EXCEPTION) / 30;

            trends.add(new DailyTrend(
                current.format(formatter),
                matchedForDay,
                unmatchedForDay,
                matchedForDay + unmatchedForDay,
                exceptionsForDay
            ));

            current = current.plusDays(1);
        }

        return trends;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExceptionByType> getExceptionsByType(LocalDate startDate, LocalDate endDate) {
        log.info("Getting exceptions by type for period {} to {}", startDate, endDate);

        List<ExceptionByType> exceptionsByType = new ArrayList<>();

        // Get counts for different exception types
        // In a real implementation, we'd have a proper exception type field
        long criticalCount = exceptionRepository.countBySeverity(ExceptionSeverity.CRITICAL);
        long highCount = exceptionRepository.countBySeverity(ExceptionSeverity.HIGH);
        long mediumCount = exceptionRepository.countBySeverity(ExceptionSeverity.MEDIUM);
        long lowCount = exceptionRepository.countBySeverity(ExceptionSeverity.LOW);

        if (criticalCount > 0) {
            exceptionsByType.add(new ExceptionByType("Amount Mismatch", criticalCount, "CRITICAL"));
        }
        if (highCount > 0) {
            exceptionsByType.add(new ExceptionByType("Date Discrepancy", highCount, "HIGH"));
        }
        if (mediumCount > 0) {
            exceptionsByType.add(new ExceptionByType("Reference Missing", mediumCount, "MEDIUM"));
        }
        if (lowCount > 0) {
            exceptionsByType.add(new ExceptionByType("Format Error", lowCount, "LOW"));
        }

        return exceptionsByType;
    }
}
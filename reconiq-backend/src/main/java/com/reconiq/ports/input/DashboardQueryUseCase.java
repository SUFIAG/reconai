package com.reconiq.ports.input;

import java.time.LocalDate;
import java.util.List;

/**
 * Input Port: Dashboard Analytics
 * Aggregated metrics for monitoring
 */
public interface DashboardQueryUseCase {

    DashboardMetrics getMetrics(LocalDate startDate, LocalDate endDate);

    List<JobSummary> getRecentJobs(int limit);

    FinancialSummary getFinancialSummary(LocalDate startDate, LocalDate endDate);

    List<DailyTrend> getTransactionTrends(LocalDate startDate, LocalDate endDate);

    List<ExceptionByType> getExceptionsByType(LocalDate startDate, LocalDate endDate);

    record DashboardMetrics(
            long totalTransactions,
            long matchedTransactions,
            long unmatchedTransactions,
            long exceptionsCount,
            double matchRate,
            double exceptionRate,
            long criticalExceptions,
            String totalVolume,
            String currency
    ) {}

    record JobSummary(
            String jobId,
            String fileName,
            String status,
            int totalRecords,
            double matchRate,
            String startedAt,
            String completedAt
    ) {}

    record FinancialSummary(
            String totalProcessed,
            String totalMatched,
            String totalUnmatched,
            String totalExceptions,
            String currency,
            List<AmountBySeverity> exceptionsByImpact
    ) {}

    record AmountBySeverity(
            String severity,
            String amount,
            int count
    ) {}

    record DailyTrend(
            String date,
            long matched,
            long unmatched,
            long total,
            long exceptions
    ) {}

    record ExceptionByType(
            String type,
            long count,
            String severity
    ) {}
}
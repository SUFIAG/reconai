package com.reconiq.ports.input;

import java.time.LocalDate;

/**
 * Input port for dashboard data retrieval
 */
public interface GetDashboardPort {
    DashboardData getDashboard(LocalDate startDate, LocalDate endDate);

    /**
     * Dashboard summary DTO
     */
    record DashboardData(
            long totalTransactions,
            long matchedTransactions,
            long unmatchedTransactions,
            long exceptionsCount,
            double matchRate,
            double exceptionRate,
            String totalAmount,
            String currency
    ) {}
}
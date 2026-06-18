package com.reconiq.application.usecase;

import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.ports.input.GetDashboardPort;
import com.reconiq.ports.output.ReconciliationExceptionRepositoryPort;
import com.reconiq.ports.output.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Use case: Get dashboard statistics
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetDashboardService implements GetDashboardPort {

    private final TransactionRepositoryPort transactionRepositoryPort;
    private final ReconciliationExceptionRepositoryPort exceptionRepositoryPort;

    @Override
    @Transactional(readOnly = true)
    public DashboardData getDashboard(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching dashboard data from {} to {}", startDate, endDate);

        // Get transaction counts
        long totalTransactions = transactionRepositoryPort.countByStatus(TransactionStatus.MATCHED) +
                transactionRepositoryPort.countByStatus(TransactionStatus.UNMATCHED) +
                transactionRepositoryPort.countByStatus(TransactionStatus.PENDING);

        long matchedTransactions = transactionRepositoryPort.countByStatus(TransactionStatus.MATCHED);
        long unmatchedTransactions = transactionRepositoryPort.countByStatus(TransactionStatus.UNMATCHED);

        // Get exception counts
        long exceptionsCount = exceptionRepositoryPort.countByStatus(ExceptionStatus.OPEN) +
                exceptionRepositoryPort.countByStatus(ExceptionStatus.IN_PROGRESS);

        // Calculate rates
        double matchRate = totalTransactions > 0 ?
                (matchedTransactions * 100.0) / totalTransactions : 0.0;
        double exceptionRate = totalTransactions > 0 ?
                (exceptionsCount * 100.0) / totalTransactions : 0.0;

        log.debug("Dashboard metrics - Total: {}, Matched: {}, Unmatched: {}, Exceptions: {}",
                totalTransactions, matchedTransactions, unmatchedTransactions, exceptionsCount);

        return new DashboardData(
                totalTransactions,
                matchedTransactions,
                unmatchedTransactions,
                exceptionsCount,
                Math.round(matchRate * 100.0) / 100.0,
                Math.round(exceptionRate * 100.0) / 100.0,
                "0.00",  // TODO: Calculate from transactions
                "USD"
        );
    }
}
package com.reconiq.config.beans;

import com.reconiq.domain.service.*;
import com.reconiq.ports.output.TransactionRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Domain Service Configuration
 * Wires PURE domain services (no Spring annotations in domain)
 * This keeps domain layer framework-agnostic and testable
 */
@Configuration
public class DomainServiceConfig {

    @Bean
    public MatchingEngine matchingEngine(
            List<MatchingStrategy> strategies,
            TransactionRepositoryPort transactionRepository) {
        return new MatchingEngine(strategies, transactionRepository);
    }

    @Bean
    public ExceptionDetectionService exceptionDetectionService() {
        return new ExceptionDetectionService();
    }

    @Bean
    public WorkflowService workflowService() {
        return new WorkflowService();
    }

    @Bean
    public ReportingService reportingService() {
        return new ReportingService();
    }
}

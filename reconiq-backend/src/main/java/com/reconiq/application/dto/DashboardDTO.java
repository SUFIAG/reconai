// File: src/main/java/com/reconiq/application/dto/DashboardDTO.java
package com.reconiq.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDTO {
    private SummaryStats summary;
    private List<RecentJob> recentJobs;
    private List<TopException> topExceptions;
    private TrendData trends;
    private LocalDateTime lastUpdated;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryStats {
        private Long totalTransactions;
        private Long matchedTransactions;
        private Long unmatchedTransactions;
        private Long totalExceptions;
        private BigDecimal totalFinancialImpact;
        private Double matchRate;
        private Long activeJobs;
        private Long completedJobs;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentJob {
        private String jobId;
        private String status;
        private LocalDateTime createdat;
        private LocalDateTime completedAt;
        private Long transactionCount;
        private Long exceptionCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopException {
        private String exceptionType;
        private Long count;
        private BigDecimal totalImpact;
        private String severity;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendData {
        private List<DailyMetric> dailyMetrics;
        private List<ExceptionTrend> exceptionTrends;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyMetric {
        private String date;
        private Long transactionCount;
        private Long exceptionCount;
        private BigDecimal financialImpact;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExceptionTrend {
        private String exceptionType;
        private List<Integer> counts;
        private List<String> dates;
    }
}
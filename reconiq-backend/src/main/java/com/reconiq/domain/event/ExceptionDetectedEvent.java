package com.reconiq.domain.event;

import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event: Reconciliation exception detected
 * Critical events should trigger alerts
 */
@Getter
@Builder
public class ExceptionDetectedEvent implements DomainEvent {
    private final String eventId;
    private final String exceptionId;
    private final String transactionId;
    private final ExceptionType type;
    private final ExceptionSeverity severity;
    private final BigDecimal financialImpact;
    private final String currency;
    private final LocalDateTime occurredAt;

    @Override
    public String getAggregateId() {
        return exceptionId;
    }

    @Override
    public String getEventType() {
        return "EXCEPTION_DETECTED";
    }

    public boolean isCritical() {
        return severity == ExceptionSeverity.CRITICAL;
    }

    public static ExceptionDetectedEvent create(
            String exceptionId,
            String transactionId,
            ExceptionType type,
            ExceptionSeverity severity,
            BigDecimal financialImpact,
            String currency) {
        return ExceptionDetectedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .exceptionId(exceptionId)
                .transactionId(transactionId)
                .type(type)
                .severity(severity)
                .financialImpact(financialImpact)
                .currency(currency)
                .occurredAt(LocalDateTime.now())
                .build();
    }
}
package com.reconiq.adapters.output.notification;

import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.ports.output.NotificationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Email notification adapter
 * Currently logs notifications - can be extended with actual email sending
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailNotificationAdapter implements NotificationPort {

    @Override
    public void send(Notification notification) {
        log.info("NOTIFICATION [{}]: To: {}, Subject: {}, Message: {}",
                notification.type(),
                notification.recipient(),
                notification.subject(),
                notification.message());

        if (notification.priority() == Priority.CRITICAL || notification.priority() == Priority.HIGH) {
            log.warn("HIGH PRIORITY NOTIFICATION: {}", notification.subject());
        }

        // TODO: Implement actual email sending using Spring Mail or external service
        // Example: mailSender.send(createMimeMessage(notification));
    }

    @Override
    public void sendCriticalAlert(String message, String recipient) {
        log.error("CRITICAL ALERT to {}: {}", recipient, message);

        // Send as high-priority notification
        send(new Notification(
                recipient,
                "CRITICAL ALERT - Immediate Action Required",
                message,
                NotificationType.EMAIL,
                Priority.CRITICAL
        ));

        // TODO: Send urgent email/SMS to finance team
        // Consider also sending SMS or Slack notification for critical alerts
    }

    /**
     * Helper method to send reconciliation job completion notification
     */
    public void notifyReconciliationComplete(ReconciliationJob job, String recipient) {
        String message = String.format(
                "Reconciliation job %s completed.\n" +
                        "Status: %s\n" +
                        "Results - Matched: %d, Unmatched: %d, Exceptions: %d\n" +
                        "Progress: %.2f%%",
                job.getId().getValue(),
                job.getStatus(),
                job.getMatchedRecords(),
                job.getUnmatchedRecords(),
                job.getExceptionsCount(),
                job.getProgressPercentage()
        );

        send(new Notification(
                recipient,
                "Reconciliation Job Completed - " + job.getFileName(),
                message,
                NotificationType.EMAIL,
                Priority.NORMAL
        ));
    }

    /**
     * Helper method to send high severity exception notification
     */
    public void notifyHighSeverityException(ReconciliationException exception, String recipient) {
        String message = String.format(
                "High severity exception detected:\n" +
                        "Type: %s\n" +
                        "Severity: %s\n" +
                        "Financial Impact: %s %s\n" +
                        "Description: %s\n" +
                        "Transaction ID: %s",
                exception.getType(),
                exception.getSeverity(),
                exception.getFinancialImpact().getCurrency(),
                exception.getFinancialImpact().getAmount(),
                exception.getDescription(),
                exception.getTransactionId().getValue()
        );

        send(new Notification(
                recipient,
                "High Severity Exception - " + exception.getType(),
                message,
                NotificationType.EMAIL,
                Priority.HIGH
        ));
    }

    /**
     * Helper method to send system error notification
     */
    public void notifySystemError(String errorMessage, Exception exception, String recipient) {
        String message = String.format(
                "System error occurred:\n" +
                        "Error: %s\n" +
                        "Exception: %s\n" +
                        "Stack trace: %s",
                errorMessage,
                exception.getClass().getSimpleName(),
                exception.getMessage()
        );

        send(new Notification(
                recipient,
                "System Error - Immediate Attention Required",
                message,
                NotificationType.EMAIL,
                Priority.CRITICAL
        ));
    }
}
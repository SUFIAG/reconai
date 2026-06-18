package com.reconiq.ports.output;

/**
 * Output Port: Notifications
 * For critical alerts (email, Slack, etc.)
 */
public interface NotificationPort {

    /**
     * Send notification
     */
    void send(Notification notification);

    /**
     * Send critical alert (high priority)
     */
    void sendCriticalAlert(String message, String recipient);

    record Notification(
            String recipient,
            String subject,
            String message,
            NotificationType type,
            Priority priority
    ) {}

    enum NotificationType {
        EMAIL, SLACK, SMS, PUSH
    }

    enum Priority {
        LOW, NORMAL, HIGH, CRITICAL
    }
}
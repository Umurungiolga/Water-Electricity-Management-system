package com.wasac.billing.dto;

import com.wasac.billing.domain.Notification;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        Long customerId,
        Long billId,
        String message,
        String notificationType,
        boolean read,
        Instant createdAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(), n.getCustomerId(), n.getBillId(), n.getMessage(),
                n.getNotificationType(), n.isRead(), n.getCreatedAt());
    }
}

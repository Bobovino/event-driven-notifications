package com.example.notifications.dto;

import com.example.notifications.domain.Notification;
import com.example.notifications.domain.NotificationStatus;

import java.time.Instant;

public record NotificationResponse(
		Long id,
		String recipientEmail,
		String subject,
		NotificationStatus status,
		int attempts,
		Instant createdAt
) {
	public static NotificationResponse from(Notification notification) {
		return new NotificationResponse(
				notification.getId(),
				notification.getRecipientEmail(),
				notification.getSubject(),
				notification.getStatus(),
				notification.getAttempts(),
				notification.getCreatedAt());
	}
}

package com.example.notifications.service;

import com.example.notifications.domain.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// stands in for a real email/SMS provider; addresses containing "fail" bounce deterministically so the retry path is testable
@Component
public class NotificationSender {

	private static final Logger log = LoggerFactory.getLogger(NotificationSender.class);

	public boolean send(Notification notification) {
		if (notification.getRecipientEmail().contains("fail")) {
			log.warn("Delivery failed for notification {} to {}", notification.getId(), notification.getRecipientEmail());
			return false;
		}
		log.info("Sent notification {} to {}: {}", notification.getId(), notification.getRecipientEmail(), notification.getSubject());
		return true;
	}
}

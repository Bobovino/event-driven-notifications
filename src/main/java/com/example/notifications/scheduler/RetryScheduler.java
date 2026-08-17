package com.example.notifications.scheduler;

import com.example.notifications.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RetryScheduler {

	private static final Logger log = LoggerFactory.getLogger(RetryScheduler.class);

	private final NotificationService notificationService;

	public RetryScheduler(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@Scheduled(fixedDelayString = "${notifications.retry-interval-ms:60000}")
	public void retryFailedDeliveries() {
		log.debug("Scanning for failed notifications to retry");
		notificationService.retryFailedDeliveries();
	}
}

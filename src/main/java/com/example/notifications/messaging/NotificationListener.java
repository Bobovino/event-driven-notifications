package com.example.notifications.messaging;

import com.example.notifications.config.RabbitConfig;
import com.example.notifications.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

	private final NotificationService notificationService;

	public NotificationListener(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@RabbitListener(queues = RabbitConfig.QUEUE)
	public void onNotificationCreated(NotificationCreatedEvent event) {
		notificationService.processDelivery(event.notificationId());
	}
}

package com.example.notifications.service;

import com.example.notifications.domain.Notification;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationSenderTest {

	private final NotificationSender notificationSender = new NotificationSender();

	@Test
	void sendsSuccessfullyForNormalAddress() {
		Notification notification = Notification.builder().id(1L).recipientEmail("ada@example.com").subject("Hi").build();

		assertThat(notificationSender.send(notification)).isTrue();
	}

	@Test
	void bouncesForAddressesContainingFail() {
		Notification notification = Notification.builder().id(1L).recipientEmail("bounces+fail@example.com").subject("Hi").build();

		assertThat(notificationSender.send(notification)).isFalse();
	}
}

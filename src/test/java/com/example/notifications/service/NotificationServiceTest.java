package com.example.notifications.service;

import com.example.notifications.domain.Notification;
import com.example.notifications.domain.NotificationStatus;
import com.example.notifications.dto.CreateNotificationRequest;
import com.example.notifications.messaging.NotificationPublisher;
import com.example.notifications.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

	@Mock
	private NotificationRepository notificationRepository;

	@Mock
	private NotificationPublisher notificationPublisher;

	@Mock
	private NotificationSender notificationSender;

	@InjectMocks
	private NotificationService notificationService;

	@Test
	void createSavesAsPendingAndPublishesEvent() {
		when(notificationRepository.save(any())).thenAnswer(invocation -> {
			Notification arg = invocation.getArgument(0);
			arg.setId(42L);
			return arg;
		});

		Notification result = notificationService.create(new CreateNotificationRequest("ada@example.com", "Hi", "Body"));

		assertThat(result.getStatus()).isEqualTo(NotificationStatus.PENDING);
		verify(notificationPublisher).publish(42L);
	}

	@Test
	void processDeliveryMarksSentWhenSenderSucceeds() {
		Notification notification = Notification.builder().id(1L).recipientEmail("ada@example.com").attempts(0)
				.status(NotificationStatus.PENDING).build();
		when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
		when(notificationSender.send(notification)).thenReturn(true);

		notificationService.processDelivery(1L);

		assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
		assertThat(notification.getAttempts()).isEqualTo(1);
	}

	@Test
	void processDeliveryMarksFailedWhenSenderFails() {
		Notification notification = Notification.builder().id(1L).recipientEmail("bad@fail.com").attempts(1)
				.status(NotificationStatus.PENDING).build();
		when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
		when(notificationSender.send(notification)).thenReturn(false);

		notificationService.processDelivery(1L);

		assertThat(notification.getStatus()).isEqualTo(NotificationStatus.FAILED);
		assertThat(notification.getAttempts()).isEqualTo(2);
	}
}

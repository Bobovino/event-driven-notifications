package com.example.notifications.service;

import com.example.notifications.domain.Notification;
import com.example.notifications.domain.NotificationStatus;
import com.example.notifications.dto.CreateNotificationRequest;
import com.example.notifications.exception.NotificationNotFoundException;
import com.example.notifications.messaging.NotificationPublisher;
import com.example.notifications.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class NotificationService {

	public static final int MAX_ATTEMPTS = 3;

	private final NotificationRepository notificationRepository;
	private final NotificationPublisher notificationPublisher;
	private final NotificationSender notificationSender;

	public NotificationService(NotificationRepository notificationRepository, NotificationPublisher notificationPublisher,
			NotificationSender notificationSender) {
		this.notificationRepository = notificationRepository;
		this.notificationPublisher = notificationPublisher;
		this.notificationSender = notificationSender;
	}

	@Transactional
	public Notification create(CreateNotificationRequest request) {
		Notification notification = notificationRepository.save(Notification.builder()
				.recipientEmail(request.recipientEmail())
				.subject(request.subject())
				.body(request.body())
				.status(NotificationStatus.PENDING)
				.attempts(0)
				.createdAt(Instant.now())
				.build());

		notificationPublisher.publish(notification.getId());
		return notification;
	}

	public Notification getById(Long id) {
		return notificationRepository.findById(id)
				.orElseThrow(() -> new NotificationNotFoundException("Notification not found: " + id));
	}

	public List<Notification> list() {
		return notificationRepository.findAll();
	}

	@Transactional
	public void processDelivery(Long notificationId) {
		Notification notification = getById(notificationId);
		notification.setAttempts(notification.getAttempts() + 1);
		notification.setLastAttemptAt(Instant.now());
		notification.setStatus(notificationSender.send(notification) ? NotificationStatus.SENT : NotificationStatus.FAILED);
	}

	@Transactional
	public void retryFailedDeliveries() {
		List<Notification> retryable = notificationRepository.findAllByStatusAndAttemptsLessThan(NotificationStatus.FAILED, MAX_ATTEMPTS);
		retryable.forEach(notification -> notificationPublisher.publish(notification.getId()));
	}
}

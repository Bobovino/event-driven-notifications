package com.example.notifications.repository;

import com.example.notifications.domain.Notification;
import com.example.notifications.domain.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

	List<Notification> findAllByStatusAndAttemptsLessThan(NotificationStatus status, int attempts);
}

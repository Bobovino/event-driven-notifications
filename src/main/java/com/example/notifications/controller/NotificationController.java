package com.example.notifications.controller;

import com.example.notifications.dto.CreateNotificationRequest;
import com.example.notifications.dto.NotificationResponse;
import com.example.notifications.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Queue and track asynchronous notification delivery")
public class NotificationController {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Queue a notification", description = "Persists the notification as PENDING and publishes it to RabbitMQ for asynchronous delivery")
	public NotificationResponse create(@Valid @RequestBody CreateNotificationRequest request) {
		return NotificationResponse.from(notificationService.create(request));
	}

	@GetMapping
	@Operation(summary = "List all notifications")
	public List<NotificationResponse> list() {
		return notificationService.list().stream().map(NotificationResponse::from).toList();
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get a notification's delivery status")
	public NotificationResponse getById(@PathVariable Long id) {
		return NotificationResponse.from(notificationService.getById(id));
	}
}

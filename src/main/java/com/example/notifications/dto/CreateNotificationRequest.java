package com.example.notifications.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request to queue a new notification for delivery")
public record CreateNotificationRequest(
		@Schema(example = "ada@example.com") @NotBlank @Email String recipientEmail,
		@Schema(example = "Your order has shipped") @NotBlank String subject,
		@Schema(example = "Hi Ada, your order #123 is on its way.") @NotBlank String body
) {
}

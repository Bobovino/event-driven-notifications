package com.example.notifications.controller;

import com.example.notifications.exception.NotificationNotFoundException;
import com.example.notifications.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private NotificationService notificationService;

	@Test
	void createWithInvalidEmailReturns400() throws Exception {
		mockMvc.perform(post("/api/notifications")
						.contentType("application/json")
						.content("{\"recipientEmail\": \"not-an-email\", \"subject\": \"Hi\", \"body\": \"Body\"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void getUnknownNotificationReturns404() throws Exception {
		when(notificationService.getById(eq(999L))).thenThrow(new NotificationNotFoundException("Notification not found: 999"));

		mockMvc.perform(get("/api/notifications/999"))
				.andExpect(status().isNotFound());
	}
}

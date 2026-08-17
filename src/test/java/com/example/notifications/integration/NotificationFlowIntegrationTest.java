package com.example.notifications.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class NotificationFlowIntegrationTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

	@Container
	@ServiceConnection
	static RabbitMQContainer rabbitmq = new RabbitMQContainer("rabbitmq:3.13-management-alpine");

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void queuedNotificationIsAsynchronouslyDeliveredByTheListener() throws Exception {
		String createResponse = mockMvc.perform(post("/api/notifications")
						.contentType("application/json")
						.content(objectMapper.writeValueAsString(java.util.Map.of(
								"recipientEmail", "ada@example.com",
								"subject", "Welcome",
								"body", "Hi Ada"))))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		Long id = objectMapper.readTree(createResponse).get("id").asLong();

		await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
			String getResponse = mockMvc.perform(get("/api/notifications/" + id))
					.andExpect(status().isOk())
					.andReturn().getResponse().getContentAsString();
			assertThat(objectMapper.readTree(getResponse).get("status").asText()).isEqualTo("SENT");
		});
	}

	@Test
	void swaggerUiAndApiDocsAreServed() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk());
	}
}

package com.example.notifications.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

	public static final String EXCHANGE = "notifications.exchange";
	public static final String QUEUE = "notifications.queue";
	public static final String ROUTING_KEY = "notification.created";

	@Bean
	public TopicExchange notificationsExchange() {
		return new TopicExchange(EXCHANGE);
	}

	@Bean
	public Queue notificationsQueue() {
		return new Queue(QUEUE, true);
	}

	@Bean
	public Binding notificationsBinding(Queue notificationsQueue, TopicExchange notificationsExchange) {
		return BindingBuilder.bind(notificationsQueue).to(notificationsExchange).with(ROUTING_KEY);
	}

	@Bean
	public MessageConverter messageConverter() {
		return new JacksonJsonMessageConverter();
	}
}

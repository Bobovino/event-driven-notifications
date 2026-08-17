package com.example.notifications;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EventDrivenNotificationsApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventDrivenNotificationsApplication.class, args);
	}
}

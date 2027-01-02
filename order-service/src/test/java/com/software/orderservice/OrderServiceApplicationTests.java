package com.software.orderservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

class OrderServiceApplicationTests {

	@Test
	void applicationEnablesRequiredSpringFeatures() {
		Class<OrderServiceApplication> application = OrderServiceApplication.class;

		org.junit.jupiter.api.Assertions.assertTrue(application.isAnnotationPresent(SpringBootApplication.class));
		org.junit.jupiter.api.Assertions.assertTrue(application.isAnnotationPresent(EnableFeignClients.class));
		org.junit.jupiter.api.Assertions.assertTrue(application.isAnnotationPresent(EnableRetry.class));
		org.junit.jupiter.api.Assertions.assertTrue(application.isAnnotationPresent(EnableScheduling.class));
	}

}

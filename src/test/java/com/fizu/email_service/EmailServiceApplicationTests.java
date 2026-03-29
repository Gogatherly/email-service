package com.fizu.email_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.mail.username=test@example.com",
		"spring.mail.password=test-password",
		"spring.kafka.listener.auto-startup=false"
})
class EmailServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}

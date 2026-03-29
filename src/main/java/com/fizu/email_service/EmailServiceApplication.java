package com.fizu.email_service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@SpringBootApplication
public class EmailServiceApplication {

	public static void main(String[] args) {
		loadDotenv();
		SpringApplication.run(EmailServiceApplication.class, args);
	}

	private static void loadDotenv() {
		Dotenv.configure()
				.ignoreIfMalformed()
				.ignoreIfMissing()
				.systemProperties()
				.load();
	}

	@Bean
	public ObjectMapper objectMapper(){
		ObjectMapper objectMapper = new ObjectMapper();
		return objectMapper;
	}
}

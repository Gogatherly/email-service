package com.fizu.email_service.listener;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fizu.email_service.dto.VerificationMessage;
import com.fizu.email_service.service.EmailService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    private static final Logger log = LoggerFactory.getLogger(EmailListener.class);
    private final ObjectMapper objectMapper;

    private final Validator validator;
    private final EmailService emailService;

    public EmailListener(ObjectMapper objectMapper, Validator validator, EmailService emailService) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.emailService = emailService;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.email-verification}",
            groupId = "${app.kafka.group.email-verification}",
            concurrency = "4"
    )
    public void verificationListener(String payload) {
        log.info("receive message : {}", payload);
        VerificationMessage message = deserialize(payload);
        validate(message);
        emailService.sendEmailVerification(message);
    }

    private VerificationMessage deserialize(String payload) {
        try {
            return objectMapper.readValue(payload, VerificationMessage.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid verification message payload", exception);
        }
    }

    private void validate(VerificationMessage message) {
        Set<ConstraintViolation<VerificationMessage>> violations = validator.validate(message);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}

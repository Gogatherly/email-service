package com.fizu.email_service.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fizu.email_service.dto.VerificationMessage;
import com.fizu.email_service.service.EmailService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class EmailListenerTest {

    @Mock
    private EmailService emailService;

    private EmailListener emailListener;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        emailListener = new EmailListener(objectMapper, validator, emailService);
    }

    @Test
    void verificationListenerShouldDelegateValidPayload() {
        String payload = "{\"email\":\"gogatherly@gmail.com\",\"code\":\"123456\"}";

        assertDoesNotThrow(() -> emailListener.verificationListener(payload));

        verify(emailService).sendEmailVerification(new VerificationMessage("gogatherly@gmail.com", "123456"));
    }

    @Test
    void verificationListenerShouldRejectMalformedPayload() {
        String payload = "{\"email\":\"user@example.com\",\"code\":}";

        assertThrows(IllegalArgumentException.class, () -> emailListener.verificationListener(payload));

        verifyNoInteractions(emailService);
    }

    @Test
    void verificationListenerShouldRejectInvalidPayload() {
        String payload = "{\"email\":\"invalid-email\",\"code\":\"\"}";

        assertThrows(ConstraintViolationException.class, () -> emailListener.verificationListener(payload));

        verifyNoInteractions(emailService);
    }
}

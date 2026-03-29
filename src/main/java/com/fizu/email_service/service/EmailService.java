package com.fizu.email_service.service;

import com.fizu.email_service.dto.VerificationMessage;

public interface EmailService {
    void sendEmailVerification(VerificationMessage message);
}

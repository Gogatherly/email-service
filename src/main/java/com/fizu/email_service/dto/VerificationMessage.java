package com.fizu.email_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VerificationMessage(
        @Email
        @NotBlank
        String email,
        @NotBlank
        String code
){}

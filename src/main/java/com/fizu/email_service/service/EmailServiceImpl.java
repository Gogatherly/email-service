package com.fizu.email_service.service;

import com.fizu.email_service.dto.VerificationMessage;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final String fromAddress;
    private final String verificationSubject;
    private final String verificationTemplate;
    private final String appName;
    private final String supportEmail;
    private final int expirationMinutes;

    public EmailServiceImpl(
            JavaMailSender mailSender,
            SpringTemplateEngine templateEngine,
            @Value("${app.mail.from:}") String fromAddress,
            @Value("${app.mail.subject.verification:Your Verification Code}") String verificationSubject,
            @Value("${app.mail.template.verification:verification-code}") String verificationTemplate,
            @Value("${app.mail.app-name:Gogatherly}") String appName,
            @Value("${app.mail.support-email:}") String supportEmail,
            @Value("${app.mail.expiration-minutes:10}") int expirationMinutes
    ) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.fromAddress = fromAddress;
        this.verificationSubject = verificationSubject;
        this.verificationTemplate = verificationTemplate;
        this.appName = appName;
        this.supportEmail = supportEmail;
        this.expirationMinutes = expirationMinutes;
    }

    @Override
    public void sendEmailVerification(VerificationMessage message) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(
                    mimeMessage,
                    MimeMessageHelper.MULTIPART_MODE_NO,
                    StandardCharsets.UTF_8.name()
            );
            helper.setTo(message.email());
            helper.setSubject(verificationSubject);
            if (!fromAddress.isBlank()) {
                helper.setFrom(fromAddress);
            }
            helper.setText(renderVerificationTemplate(message), true);
        } catch (MessagingException exception) {
            throw new IllegalStateException("Failed to prepare verification email", exception);
        }

        mailSender.send(mimeMessage);
    }

    private String renderVerificationTemplate(VerificationMessage message) {
        Context context = new Context();
        context.setVariable("code", message.code());
        context.setVariable("recipientEmail", message.email());
        context.setVariable("appName", appName);
        context.setVariable("supportEmail", supportEmail);
        context.setVariable("expirationMinutes", expirationMinutes);
        return templateEngine.process(verificationTemplate, context);
    }
}

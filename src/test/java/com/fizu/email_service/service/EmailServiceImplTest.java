package com.fizu.email_service.service;

import com.fizu.email_service.dto.VerificationMessage;
import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.spring6.SpringTemplateEngine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmailServiceImplTest {

    private JavaMailSender mailSender;
    private MimeMessage mimeMessage;
    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(templateResolver());

        mailSender = mock(JavaMailSender.class);
        mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService = new EmailServiceImpl(
                mailSender,
                templateEngine,
                "afisfisabilillah21@gmail.com",
                "Your Verification Code",
                "verification-code",
                "Gogatherly",
                "afisifsabilillah21@gmail.com",
                10
        );
    }

    @Test
    void sendEmailVerificationShouldRenderHtmlTemplate() throws Exception {
        emailService.sendEmailVerification(new VerificationMessage("gogatherky@gmail.com", "123456"));

        verify(mailSender).send(same(mimeMessage));

        assertEquals("Your Verification Code", mimeMessage.getSubject());
        assertEquals("afisfisabilillah21@gmail.com", ((Address) mimeMessage.getFrom()[0]).toString());
        assertEquals("gogatherky@gmail.com", mimeMessage.getRecipients(Message.RecipientType.TO)[0].toString());

        String content = mimeMessage.getContent().toString();
        assertTrue(content.contains("123456"));
        assertTrue(content.contains("Verification Code"));
        assertTrue(content.contains("gogatherky@gmail.com"));
    }

    private ClassLoaderTemplateResolver templateResolver() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        return resolver;
    }
}

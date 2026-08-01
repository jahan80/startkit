package com.jahan.starterkit.modules.email.service;

import com.jahan.starterkit.modules.email.dto.EmailRequest;
import com.jahan.starterkit.modules.email.entity.EmailLog;
import com.jahan.starterkit.modules.email.repository.EmailLogRepository;
import com.jahan.starterkit.shared.exception.BusinessException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final EmailLogRepository emailLogRepository;  // ← اضافه شد

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailService(
            JavaMailSender mailSender,
            TemplateEngine templateEngine,
            EmailLogRepository emailLogRepository  // ← اضافه شد
    ) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.emailLogRepository = emailLogRepository;
    }

    // ================================================================
    //  PUBLIC METHODS
    // ================================================================

    /**
     * ارسال ایمیل ساده (متن ساده) با ذخیره لاگ
     */
    @Transactional
    public void sendSimpleEmail(EmailRequest request) {
        EmailLog emailLog = createEmailLog(request);
        emailLog.setStatus("PENDING");

        try {
            log.info("Sending simple email to: {}", request.getTo());

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(request.getTo());
            message.setSubject(request.getSubject());
            message.setText(request.getBody());

            mailSender.send(message);

            log.info("Email sent successfully to: {}", request.getTo());

            // به‌روزرسانی لاگ به موفق
            emailLog.setStatus("SENT");
            emailLog.setSentAt(LocalDateTime.now());
            emailLogRepository.save(emailLog);

        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", request.getTo(), e.getMessage());

            // به‌روزرسانی لاگ به خطا
            emailLog.setStatus("FAILED");
            emailLog.setErrorMessage(e.getMessage());
            emailLogRepository.save(emailLog);

            throw new BusinessException("Failed to send email: " + e.getMessage());
        }
    }

    /**
     * ارسال ایمیل HTML (با قالب Thymeleaf) با ذخیره لاگ
     */
    @Transactional
    public void sendHtmlEmail(EmailRequest request) {
        EmailLog emailLog = createEmailLog(request);
        emailLog.setStatus("PENDING");

        try {
            log.info("Sending HTML email to: {}", request.getTo());

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(request.getTo());
            helper.setSubject(request.getSubject());

            String htmlContent = buildEmailContent(request.getTemplateName(), request.getBody());
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("HTML email sent successfully to: {}", request.getTo());

            // به‌روزرسانی لاگ به موفق
            emailLog.setStatus("SENT");
            emailLog.setSentAt(LocalDateTime.now());
            emailLogRepository.save(emailLog);

        } catch (MessagingException e) {
            log.error("Failed to send HTML email to {}: {}", request.getTo(), e.getMessage());

            // به‌روزرسانی لاگ به خطا
            emailLog.setStatus("FAILED");
            emailLog.setErrorMessage(e.getMessage());
            emailLogRepository.save(emailLog);

            throw new BusinessException("Failed to send HTML email: " + e.getMessage());
        }
    }

    // ================================================================
    //  HELPER METHODS
    // ================================================================

    public void sendVerificationEmail(String email, String token) {
        String subject = "Verify Your Account";
        String verifyUrl = "http://localhost:8080/auth/verify?token=" + token;

        EmailRequest request = new EmailRequest();
        request.setTo(email);
        request.setSubject(subject);
        request.setTemplateName("verification-email");
        request.setBody("Click the link to verify your account: " + verifyUrl);

        sendHtmlEmail(request);
    }

    public void sendPasswordResetEmail(String email, String token) {
        String subject = "Reset Your Password";
        String resetUrl = "http://localhost:8080/auth/reset-password?token=" + token;

        EmailRequest request = new EmailRequest();
        request.setTo(email);
        request.setSubject(subject);
        request.setTemplateName("reset-password-email");
        request.setBody("Click the link to reset your password: " + resetUrl);

        sendHtmlEmail(request);
    }

    // ================================================================
    //  PRIVATE METHODS
    // ================================================================

    private EmailLog createEmailLog(EmailRequest request) {
        EmailLog emailLog = new EmailLog();
        emailLog.setRecipientEmail(request.getTo());
        emailLog.setSubject(request.getSubject());
        emailLog.setBody(request.getBody());
        emailLog.setTemplateName(request.getTemplateName());
        emailLog.setCreatedAt(LocalDateTime.now());
        emailLog.setStatus("PENDING");
        return emailLogRepository.save(emailLog);  // ذخیره اولیه
    }

    private String buildEmailContent(String templateName, String content) {
        try {
            Context context = new Context();
            context.setVariable("content", content);
            context.setVariable("appName", "StarterKit");
            context.setVariable("year", java.time.Year.now().getValue());

            return templateEngine.process(templateName, context);

        } catch (Exception e) {
            log.warn("Failed to process template '{}', using plain text", templateName);
            return content;
        }
    }
    // در EmailService.java اضافه کنید:

    public void sendOtpEmail(String email, String otp) {
        String subject = "🔐 Your OTP Verification Code";
        String body = "Your OTP code is: " + otp + "\n\n" +
                "This code will expire in 10 minutes.\n" +
                "If you did not request this, please ignore this email.";

        EmailRequest request = new EmailRequest();
        request.setTo(email);
        request.setSubject(subject);
        request.setBody(body);

        sendSimpleEmail(request);
    }
}
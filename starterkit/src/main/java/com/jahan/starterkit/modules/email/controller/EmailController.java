package com.jahan.starterkit.modules.email.controller;

import com.jahan.starterkit.modules.email.dto.EmailRequest;
import com.jahan.starterkit.modules.email.service.EmailService;
import com.jahan.starterkit.shared.dto.ApiResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping("/send")
    public ApiResponse<Void> sendEmail(@RequestBody EmailRequest request) {
        emailService.sendSimpleEmail(request);
        return new ApiResponse<>(true, "Email sent successfully.", null);
    }

    @PostMapping("/send-html")
    public ApiResponse<Void> sendHtmlEmail(@RequestBody EmailRequest request) {
        emailService.sendHtmlEmail(request);
        return new ApiResponse<>(true, "HTML email sent successfully.", null);
    }

    @PostMapping("/verify")
    public ApiResponse<Void> sendVerificationEmail(@RequestBody EmailRequest request) {
        // اینجا باید توکن تولید کنید و به کاربر بفرستید
        emailService.sendVerificationEmail(request.getTo(), "sample-token-123");
        return new ApiResponse<>(true, "Verification email sent.", null);
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> sendPasswordResetEmail(@RequestBody EmailRequest request) {
        emailService.sendPasswordResetEmail(request.getTo(), "reset-token-123");
        return new ApiResponse<>(true, "Password reset email sent.", null);
    }
}
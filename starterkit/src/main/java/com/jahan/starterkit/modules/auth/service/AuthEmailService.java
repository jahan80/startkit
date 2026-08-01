package com.jahan.starterkit.modules.auth.service;

import com.jahan.starterkit.modules.auth.entity.VerificationToken;
import com.jahan.starterkit.modules.auth.repository.VerificationTokenRepository;
import com.jahan.starterkit.modules.email.service.EmailService;
import com.jahan.starterkit.shared.exception.ConflictException;
import com.jahan.starterkit.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
public class AuthEmailService {

    private static final int VERIFICATION_TOKEN_EXPIRY_MINUTES = 1440; // 24 hours
    private static final int PASSWORD_RESET_TOKEN_EXPIRY_MINUTES = 60; // 1 hour
    private static final int OTP_EXPIRY_MINUTES = 10; // 10 minutes
    private static final int MAX_OTP_ATTEMPTS = 3;

    private final VerificationTokenRepository verificationTokenRepository;
    private final EmailService emailService;

    public AuthEmailService(
            VerificationTokenRepository verificationTokenRepository,
            EmailService emailService
    ) {
        this.verificationTokenRepository = verificationTokenRepository;
        this.emailService = emailService;
    }

    // ================================================================
    //  LINK VERIFICATION
    // ================================================================

    public String generateVerificationToken(String username) {
        verificationTokenRepository.deleteByUsername(username);

        VerificationToken token = new VerificationToken(username, VERIFICATION_TOKEN_EXPIRY_MINUTES);
        verificationTokenRepository.save(token);
        return token.getToken();
    }

    public void sendVerificationEmail(String email, String token) {
        emailService.sendVerificationEmail(email, token);
    }

    public VerificationToken validateLinkToken(String token) {
        VerificationToken verificationToken = verificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid token"));

        if (!"LINK".equals(verificationToken.getVerificationType())) {
            throw new ConflictException("Invalid token type");
        }

        if (verificationToken.isUsed()) {
            throw new ConflictException("Token already used");
        }

        if (verificationToken.isExpired()) {
            throw new ConflictException("Token expired");
        }

        return verificationToken;
    }

    public void markLinkTokenAsUsed(VerificationToken token) {
        token.setUsed(true);
        verificationTokenRepository.save(token);
    }

    // ================================================================
    //  OTP VERIFICATION
    // ================================================================

    public String generateOtp(String username) {
        verificationTokenRepository.deleteByUsername(username);

        String otp = String.format("%06d", new Random().nextInt(999999));
        VerificationToken token = new VerificationToken(username, otp, OTP_EXPIRY_MINUTES);
        verificationTokenRepository.save(token);
        return otp;
    }

    public void sendOtpEmail(String email, String otp) {
        emailService.sendOtpEmail(email, otp);
    }

    public boolean validateOtp(String username, String otpCode) {
        VerificationToken token = verificationTokenRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("No OTP found for this user"));

        if (!"OTP".equals(token.getVerificationType())) {
            throw new ConflictException("Invalid token type");
        }

        if (token.isOtpUsed()) {
            throw new ConflictException("OTP already used");
        }

        if (token.isOtpExpired()) {
            throw new ConflictException("OTP expired. Please request a new one.");
        }

        if (token.getOtpAttempts() >= MAX_OTP_ATTEMPTS) {
            throw new ConflictException("Too many failed attempts. Please request a new OTP.");
        }

        if (!token.getOtpCode().equals(otpCode)) {
            token.setOtpAttempts(token.getOtpAttempts() + 1);
            verificationTokenRepository.save(token);
            throw new ConflictException("Invalid OTP. " +
                    (MAX_OTP_ATTEMPTS - token.getOtpAttempts()) + " attempts remaining.");
        }

        token.setOtpUsed(true);
        verificationTokenRepository.save(token);
        return true;
    }

    // ================================================================
    //  PASSWORD RESET
    // ================================================================

    public String generateResetToken(String username) {
        VerificationToken resetToken = new VerificationToken(username, PASSWORD_RESET_TOKEN_EXPIRY_MINUTES);
        verificationTokenRepository.save(resetToken);
        return resetToken.getToken();
    }

    public void sendPasswordResetEmail(String email, String token) {
        emailService.sendPasswordResetEmail(email, token);
    }

    public VerificationToken validateResetToken(String token) {
        return validateLinkToken(token);
    }

    // ================================================================
    //  COMMON METHODS
    // ================================================================

    public void deleteTokensByUsername(String username) {
        verificationTokenRepository.deleteByUsername(username);
    }

    public VerificationToken getTokenByUsername(String username) {
        return verificationTokenRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("No token found for this user"));
    }
}
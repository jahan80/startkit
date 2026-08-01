package com.jahan.starterkit.modules.auth.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "verification_tokens")
@Data
public class VerificationToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private String username;

    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    private boolean used = false;

    // ===== OTP Fields =====

    @Column(name = "otp_code")
    private String otpCode;

    @Column(name = "otp_expiry")
    private LocalDateTime otpExpiry;

    @Column(name = "otp_used")
    private boolean otpUsed = false;

    @Column(name = "otp_attempts")
    private int otpAttempts = 0;

    @Column(name = "verification_type", nullable = false)
    private String verificationType; // "LINK" or "OTP"

    // ===== Constructors =====

    public VerificationToken() {}

    // ===== Constructor for LINK =====
    public VerificationToken(String username, int expiryInMinutes) {
        this.token = UUID.randomUUID().toString();
        this.username = username;
        this.expiryDate = LocalDateTime.now().plusMinutes(expiryInMinutes);
        this.verificationType = "LINK";
        this.used = false;
    }

    // ===== Constructor for OTP =====
    public VerificationToken(String username, String otpCode, int expiryInMinutes) {
        this.token = UUID.randomUUID().toString();
        this.username = username;
        this.expiryDate = LocalDateTime.now().plusMinutes(expiryInMinutes);
        this.otpCode = otpCode;
        this.otpExpiry = LocalDateTime.now().plusMinutes(expiryInMinutes);
        this.verificationType = "OTP";
        this.used = false;
        this.otpUsed = false;
        this.otpAttempts = 0;
    }

    // ===== Methods =====

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryDate);
    }

    public boolean isOtpExpired() {
        return otpExpiry != null && LocalDateTime.now().isAfter(otpExpiry);
    }

    public boolean isOtpValid() {
        return otpCode != null && !otpUsed && !isOtpExpired();
    }

    public boolean isLinkValid() {
        return !used && !isExpired();
    }
}
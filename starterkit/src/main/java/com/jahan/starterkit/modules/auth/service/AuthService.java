package com.jahan.starterkit.modules.auth.service;

import com.jahan.starterkit.modules.auth.dto.LoginRequest;
import com.jahan.starterkit.modules.auth.dto.LoginResponse;
import com.jahan.starterkit.modules.auth.dto.RegisterRequest;
import com.jahan.starterkit.modules.auth.dto.RegisterResponse;
import com.jahan.starterkit.modules.auth.entity.VerificationToken;
import com.jahan.starterkit.modules.auth.jwt.JwtService;
import com.jahan.starterkit.modules.user.entity.User;
import com.jahan.starterkit.shared.dto.ApiResponse;
import com.jahan.starterkit.shared.exception.BadRequestException;
import com.jahan.starterkit.shared.exception.ConflictException;
import com.jahan.starterkit.shared.exception.ResourceNotFoundException;
import com.jahan.starterkit.shared.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final AuthValidationService validationService;
    private final AuthUserService userService;
    private final AuthTokenService tokenService;
    private final AuthEmailService emailService;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            AuthValidationService validationService,
            AuthUserService userService,
            AuthTokenService tokenService,
            AuthEmailService emailService,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.validationService = validationService;
        this.userService = userService;
        this.tokenService = tokenService;
        this.emailService = emailService;
        this.jwtService = jwtService;
    }

    // ================================================================
    //  LOGIN
    // ================================================================

    public ApiResponse<LoginResponse> login(LoginRequest request, HttpServletRequest httpRequest) {
        log.info("========== LOGIN START ==========");

        validationService.validateLogin(request);

        String username = request.getUsername();
        String password = request.getPassword();
        log.info("Login attempt for username: {}", username);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userService.findByUsername(userDetails.getUsername());

        if (!user.isVerified()) {
            throw new UnauthorizedException("Please verify your email first. Check your inbox.");
        }

        String accessToken = tokenService.generateAccessToken(userDetails);
        String refreshToken = tokenService.generateRefreshToken(userDetails);
        tokenService.saveRefreshToken(user, refreshToken);
        userService.updateUser(user);

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setUsername(user.getUsername());
        loginResponse.setToken(accessToken);
        loginResponse.setRefreshToken(refreshToken);

        log.info("========== LOGIN END ==========");
        return new ApiResponse<>(true, "Login successful.", loginResponse);
    }

    // ================================================================
    //  REGISTER
    // ================================================================

    @Transactional
    public ApiResponse<RegisterResponse> register(RegisterRequest request, HttpServletRequest httpRequest) {
        log.info("========== REGISTER START ==========");

        validationService.validateRegister(request);

        String username = request.getUsername();
        String email = request.getEmail();
        String password = request.getPassword();
        String verificationMethod = request.getVerificationMethod();
        log.info("Registration attempt for username: {}, email: {}, verificationMethod: {}", username, email, verificationMethod);

        userService.checkUsernameExists(username);
        userService.checkEmailExists(email);

        User user = userService.createUser(username, email, password);

        RegisterResponse registerResponse = new RegisterResponse();
        registerResponse.setUsername(user.getUsername());

        // ===== انتخاب روش تایید =====
        if ("OTP".equalsIgnoreCase(verificationMethod)) {
            // روش OTP
            String otp = emailService.generateOtp(username);
            emailService.sendOtpEmail(email, otp);

            log.info("========== REGISTER END (OTP) ==========");
            return new ApiResponse<>(
                    true,
                    "Registration successful. OTP sent to your email. Please verify with OTP.",
                    registerResponse
            );
        } else {
            // روش LINK (پیش‌فرض)
            String verificationToken = emailService.generateVerificationToken(username);
            emailService.sendVerificationEmail(email, verificationToken);

            log.info("========== REGISTER END (LINK) ==========");
            return new ApiResponse<>(
                    true,
                    "Registration successful. Please check your email to verify your account.",
                    registerResponse
            );
        }
    }

    // ================================================================
    //  REFRESH TOKEN
    // ================================================================

    public ApiResponse<LoginResponse> refreshToken(String refreshToken) {
        log.info("========== REFRESH TOKEN START ==========");

        tokenService.validateRefreshToken(refreshToken);
        String username = tokenService.extractUsernameFromRefreshToken(refreshToken);
        User user = userService.findByUsername(username);
        tokenService.validateRefreshTokenMatch(user, refreshToken);

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();

        String newAccessToken = tokenService.generateAccessToken(userDetails);

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setUsername(user.getUsername());
        loginResponse.setToken(newAccessToken);
        loginResponse.setRefreshToken(refreshToken);

        log.info("========== REFRESH TOKEN END ==========");
        return new ApiResponse<>(true, "Token refreshed successfully.", loginResponse);
    }

    // ================================================================
    //  LOGOUT
    // ================================================================

    @Transactional
    public void logout(String refreshToken) {
        log.info("========== LOGOUT START ==========");

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadRequestException("Refresh token is required");
        }

        User user = userService.findByRefreshToken(refreshToken);
        tokenService.clearRefreshToken(user);
        userService.updateUser(user);

        log.info("User logged out successfully: {}", user.getUsername());
        log.info("========== LOGOUT END ==========");
    }

    // ================================================================
    //  EMAIL VERIFICATION (LINK)
    // ================================================================

    @Transactional
    public ApiResponse<Void> verifyEmail(String token) {
        log.info("========== VERIFY EMAIL START ==========");

        try {
            VerificationToken verificationToken = emailService.validateLinkToken(token);
            User user = userService.findByUsername(verificationToken.getUsername());

            if (user.isVerified()) {
                return new ApiResponse<>(false, "Email already verified. Please login.", null);
            }

            userService.verifyUser(user);
            emailService.markLinkTokenAsUsed(verificationToken);

            log.info("Email verified successfully for user: {}", user.getUsername());
            return new ApiResponse<>(true, "Email verified successfully. You can now login.", null);

        } catch (ResourceNotFoundException e) {
            log.warn("Invalid token: {}", token);
            return new ApiResponse<>(false, "Invalid or expired verification link. Please request a new one.", null);

        } catch (ConflictException e) {
            log.warn("Token already used or expired: {}", token);
            return new ApiResponse<>(false, e.getMessage() + " Please request a new verification email.", null);
        }
    }

    public ApiResponse<Void> resendVerificationEmail(String username) {
        log.info("========== RESEND VERIFICATION EMAIL START ==========");

        try {
            User user = userService.findByUsername(username);

            if (user.isVerified()) {
                return new ApiResponse<>(false, "Email already verified. Please login.", null);
            }

            emailService.deleteTokensByUsername(username);
            String verificationToken = emailService.generateVerificationToken(username);
            emailService.sendVerificationEmail(user.getEmail(), verificationToken);

            log.info("Verification email resent to: {}", user.getEmail());
            return new ApiResponse<>(true, "New verification email sent successfully. Please check your inbox.", null);

        } catch (ResourceNotFoundException e) {
            return new ApiResponse<>(false, "User not found. Please register first.", null);
        } catch (Exception e) {
            log.error("Failed to resend verification email: {}", e.getMessage());
            return new ApiResponse<>(false, "Failed to send verification email. Please try again later.", null);
        }
    }

    // ================================================================
    //  OTP VERIFICATION
    // ================================================================

    public ApiResponse<Void> requestOtp(String username) {
        log.info("========== REQUEST OTP START ==========");

        try {
            User user = userService.findByUsername(username);

            if (user.isVerified()) {
                return new ApiResponse<>(false, "Email already verified. Please login.", null);
            }

            String otp = emailService.generateOtp(username);
            emailService.sendOtpEmail(user.getEmail(), otp);

            log.info("OTP sent to: {}", user.getEmail());
            return new ApiResponse<>(true, "OTP sent successfully. Please check your email.", null);

        } catch (ResourceNotFoundException e) {
            return new ApiResponse<>(false, "User not found. Please register first.", null);
        } catch (Exception e) {
            log.error("Failed to send OTP: {}", e.getMessage());
            return new ApiResponse<>(false, "Failed to send OTP. Please try again later.", null);
        }
    }

    @Transactional
    public ApiResponse<Void> verifyWithOtp(String username, String otpCode) {
        log.info("========== VERIFY WITH OTP START ==========");

        try {
            User user = userService.findByUsername(username);

            if (user.isVerified()) {
                return new ApiResponse<>(false, "Email already verified. Please login.", null);
            }

            boolean isValid = emailService.validateOtp(username, otpCode);

            if (isValid) {
                userService.verifyUser(user);
                log.info("User verified with OTP: {}", username);
                return new ApiResponse<>(true, "Email verified successfully with OTP. You can now login.", null);
            }

            return new ApiResponse<>(false, "Invalid OTP. Please try again.", null);

        } catch (ResourceNotFoundException e) {
            return new ApiResponse<>(false, "No OTP found. Please request a new one.", null);
        } catch (ConflictException e) {
            return new ApiResponse<>(false, e.getMessage(), null);
        } catch (Exception e) {
            log.error("OTP verification failed: {}", e.getMessage());
            return new ApiResponse<>(false, "OTP verification failed. Please try again.", null);
        }
    }

    // ================================================================
    //  PASSWORD RESET
    // ================================================================

    public void forgotPassword(String email) {
        log.info("========== FORGOT PASSWORD START ==========");

        User user = userService.findByEmail(email);
        emailService.deleteTokensByUsername(user.getUsername());

        String resetToken = emailService.generateResetToken(user.getUsername());
        emailService.sendPasswordResetEmail(email, resetToken);

        log.info("Password reset email sent to: {}", email);
        log.info("========== FORGOT PASSWORD END ==========");
    }

    @Transactional
    public void resetPassword(String token, String newPassword, String confirmPassword) {
        log.info("========== RESET PASSWORD START ==========");

        validationService.validatePasswordLength(newPassword);
        validationService.validatePasswordsMatch(newPassword, confirmPassword);

        VerificationToken resetToken = emailService.validateResetToken(token);
        User user = userService.findByUsername(resetToken.getUsername());

        userService.updatePassword(user, newPassword);
        emailService.markLinkTokenAsUsed(resetToken);

        log.info("Password reset successfully for user: {}", user.getUsername());
        log.info("========== RESET PASSWORD END ==========");
    }

    // ================================================================
    //  UTILITY METHODS
    // ================================================================

    public User getCurrentUser() {
        Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new UnauthorizedException("User is not authenticated");
        }
        return userService.findByUsername(authentication.getName());
    }
}
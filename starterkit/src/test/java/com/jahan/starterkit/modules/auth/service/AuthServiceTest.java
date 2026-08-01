package com.jahan.starterkit.modules.auth.service;

import com.jahan.starterkit.modules.auth.dto.LoginRequest;
import com.jahan.starterkit.modules.auth.dto.RegisterRequest;
import com.jahan.starterkit.modules.auth.entity.VerificationToken;
import com.jahan.starterkit.modules.auth.jwt.JwtService;
import com.jahan.starterkit.modules.user.entity.User;
import com.jahan.starterkit.shared.dto.ApiResponse;
import com.jahan.starterkit.shared.exception.BadRequestException;
import com.jahan.starterkit.shared.exception.ConflictException;
import com.jahan.starterkit.shared.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private AuthValidationService validationService;

    @Mock
    private AuthUserService userService;

    @Mock
    private AuthTokenService tokenService;

    @Mock
    private AuthEmailService emailService;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private User unverifiedUser;
    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("encodedPassword");
        testUser.setVerified(true);

        unverifiedUser = new User();
        unverifiedUser.setUsername("unverifieduser");
        unverifiedUser.setEmail("unverified@example.com");
        unverifiedUser.setPassword("encodedPassword");
        unverifiedUser.setVerified(false);

        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("12345678");

        registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("new@example.com");
        registerRequest.setPassword("12345678");
        registerRequest.setPasswordConfirmation("12345678");
        registerRequest.setVerificationMethod("LINK");
    }

    // ============================================================
    //  تست‌های LOGIN
    // ============================================================

    @Test
    void login_WithValidCredentials_ShouldReturnLoginResponse() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(
                org.springframework.security.core.userdetails.User
                        .withUsername("testuser")
                        .password("encodedPassword")
                        .authorities("ROLE_USER")
                        .build()
        );
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        when(tokenService.generateAccessToken(any())).thenReturn("access-token");
        when(tokenService.generateRefreshToken(any())).thenReturn("refresh-token");

        var response = authService.login(loginRequest, null);

        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getUsername()).isEqualTo("testuser");
        assertThat(response.getData().getToken()).isEqualTo("access-token");

        verify(userService).updateUser(any(User.class));
    }

    @Test
    void login_WithUnverifiedUser_ShouldThrowUnauthorizedException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(
                org.springframework.security.core.userdetails.User
                        .withUsername("unverifieduser")
                        .password("encodedPassword")
                        .authorities("ROLE_USER")
                        .build()
        );
        when(userService.findByUsername("unverifieduser")).thenReturn(unverifiedUser);

        assertThatThrownBy(() -> authService.login(loginRequest, null))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Please verify your email first");
    }

    // ============================================================
    //  تست‌های REGISTER
    // ============================================================

    @Test
    void register_WithNewUser_ShouldReturnRegisterResponse() {
        when(userService.createUser(anyString(), anyString(), anyString())).thenReturn(testUser);
        when(emailService.generateVerificationToken(anyString())).thenReturn("verification-token");

        var response = authService.register(registerRequest, null);

        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getUsername()).isEqualTo("testuser");

        verify(emailService).sendVerificationEmail(anyString(), anyString());
    }

    @Test
    void register_WithExistingUsername_ShouldThrowConflictException() {
        doThrow(new ConflictException("Username already exists."))
                .when(userService).checkUsernameExists(anyString());

        assertThatThrownBy(() -> authService.register(registerRequest, null))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Username already exists");
    }

    @Test
    void register_WithExistingEmail_ShouldThrowConflictException() {
        doThrow(new ConflictException("Email already registered."))
                .when(userService).checkEmailExists(anyString());

        assertThatThrownBy(() -> authService.register(registerRequest, null))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    void register_WithOTPMethod_ShouldSendOTP() {
        registerRequest.setVerificationMethod("OTP");
        when(userService.createUser(anyString(), anyString(), anyString())).thenReturn(testUser);
        when(emailService.generateOtp(anyString())).thenReturn("123456");

        var response = authService.register(registerRequest, null);

        assertThat(response.getData().getUsername()).isEqualTo("testuser");
        verify(emailService).sendOtpEmail(anyString(), anyString());
    }

    // ============================================================
    //  تست‌های REFRESH TOKEN
    // ============================================================

    @Test
    void refreshToken_WithValidRefreshToken_ShouldReturnNewAccessToken() {
        String refreshToken = "valid-refresh-token";

        when(tokenService.validateRefreshToken(refreshToken)).thenReturn(true);
        when(tokenService.extractUsernameFromRefreshToken(refreshToken)).thenReturn("testuser");
        when(userService.findByUsername("testuser")).thenReturn(testUser);
        doNothing().when(tokenService).validateRefreshTokenMatch(testUser, refreshToken);
        when(tokenService.generateAccessToken(any())).thenReturn("new-access-token");

        var response = authService.refreshToken(refreshToken);

        assertThat(response).isNotNull();
        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData().getToken()).isEqualTo("new-access-token");
    }

    // ============================================================
    //  تست‌های LOGOUT
    // ============================================================

    @Test
    void logout_WithValidRefreshToken_ShouldClearTokens() {
        String refreshToken = "valid-refresh-token";
        when(userService.findByRefreshToken(refreshToken)).thenReturn(testUser);

        authService.logout(refreshToken);

        verify(tokenService).clearRefreshToken(testUser);
        verify(userService).updateUser(testUser);
    }

    @Test
    void logout_WithNullRefreshToken_ShouldThrowBadRequestException() {
        assertThatThrownBy(() -> authService.logout(null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Refresh token is required");
    }

    @Test
    void logout_WithBlankRefreshToken_ShouldThrowBadRequestException() {
        assertThatThrownBy(() -> authService.logout(""))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Refresh token is required");
    }

    // ============================================================
    //  تست‌های EMAIL VERIFICATION
    // ============================================================

    @Test
    void verifyEmail_WithValidToken_ShouldVerifyUser() {
        String token = "valid-token";
        VerificationToken verificationToken = new VerificationToken("unverifieduser", 1440);
        verificationToken.setVerificationType("LINK");

        when(emailService.validateLinkToken(token)).thenReturn(verificationToken);
        when(userService.findByUsername("unverifieduser")).thenReturn(unverifiedUser);

        ApiResponse<Void> response = authService.verifyEmail(token);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Email verified successfully. You can now login.");
        verify(userService).verifyUser(unverifiedUser);
        verify(emailService).markLinkTokenAsUsed(verificationToken);
    }

    @Test
    void verifyEmail_WithAlreadyVerifiedUser_ShouldReturnFalse() {
        String token = "valid-token";
        VerificationToken verificationToken = new VerificationToken("testuser", 1440);
        verificationToken.setVerificationType("LINK");

        when(emailService.validateLinkToken(token)).thenReturn(verificationToken);
        when(userService.findByUsername("testuser")).thenReturn(testUser);

        ApiResponse<Void> response = authService.verifyEmail(token);

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getMessage()).isEqualTo("Email already verified. Please login.");
        verify(userService, never()).verifyUser(any());
    }

    // ============================================================
    //  تست‌های OTP VERIFICATION
    // ============================================================

    @Test
    void requestOtp_WithValidUser_ShouldSendOTP() {
        when(userService.findByUsername("unverifieduser")).thenReturn(unverifiedUser);
        when(emailService.generateOtp("unverifieduser")).thenReturn("123456");

        ApiResponse<Void> response = authService.requestOtp("unverifieduser");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("OTP sent successfully. Please check your email.");
        verify(emailService).sendOtpEmail(unverifiedUser.getEmail(), "123456");
    }

    @Test
    void requestOtp_WithAlreadyVerifiedUser_ShouldReturnFalse() {
        when(userService.findByUsername("testuser")).thenReturn(testUser);

        ApiResponse<Void> response = authService.requestOtp("testuser");

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getMessage()).isEqualTo("Email already verified. Please login.");
        verify(emailService, never()).sendOtpEmail(any(), any());
    }

    @Test
    void verifyWithOtp_WithValidOtp_ShouldVerifyUser() {
        String otpCode = "123456";
        when(userService.findByUsername("unverifieduser")).thenReturn(unverifiedUser);
        when(emailService.validateOtp("unverifieduser", otpCode)).thenReturn(true);

        ApiResponse<Void> response = authService.verifyWithOtp("unverifieduser", otpCode);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Email verified successfully with OTP. You can now login.");
        verify(userService).verifyUser(unverifiedUser);
    }

    @Test
    void verifyWithOtp_WithInvalidOtp_ShouldReturnFalse() {
        String otpCode = "000000";
        when(userService.findByUsername("unverifieduser")).thenReturn(unverifiedUser);
        when(emailService.validateOtp("unverifieduser", otpCode))
                .thenThrow(new ConflictException("Invalid OTP. 2 attempts remaining."));

        ApiResponse<Void> response = authService.verifyWithOtp("unverifieduser", otpCode);

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getMessage()).contains("Invalid OTP");
        verify(userService, never()).verifyUser(any());
    }

    // ============================================================
    //  تست‌های PASSWORD RESET
    // ============================================================

    @Test
    void forgotPassword_WithValidEmail_ShouldSendResetEmail() {
        String email = "test@example.com";
        when(userService.findByEmail(email)).thenReturn(testUser);
        when(emailService.generateResetToken("testuser")).thenReturn("reset-token");

        authService.forgotPassword(email);

        verify(emailService).deleteTokensByUsername("testuser");
        verify(emailService).sendPasswordResetEmail(email, "reset-token");
    }

    @Test
    void resetPassword_WithValidToken_ShouldResetPassword() {
        String token = "reset-token";
        String newPassword = "87654321";
        String confirmPassword = "87654321";
        VerificationToken resetToken = new VerificationToken("testuser", 60);
        resetToken.setVerificationType("LINK");

        when(emailService.validateResetToken(token)).thenReturn(resetToken);
        when(userService.findByUsername("testuser")).thenReturn(testUser);

        authService.resetPassword(token, newPassword, confirmPassword);

        verify(validationService).validatePasswordLength(newPassword);
        verify(validationService).validatePasswordsMatch(newPassword, confirmPassword);
        verify(userService).updatePassword(testUser, newPassword);
        verify(emailService).markLinkTokenAsUsed(resetToken);
    }

    // ============================================================
    //  تست‌های UTILITY METHODS
    // ============================================================

    @Test
    void getCurrentUser_WithAuthenticatedUser_ShouldReturnUser() {
        var securityContext = mock(org.springframework.security.core.context.SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("testuser");

        org.springframework.security.core.context.SecurityContextHolder
                .setContext(securityContext);

        when(userService.findByUsername("testuser")).thenReturn(testUser);

        User currentUser = authService.getCurrentUser();

        assertThat(currentUser).isNotNull();
        assertThat(currentUser.getUsername()).isEqualTo("testuser");
    }

    @Test
    void getCurrentUser_WithUnauthenticatedUser_ShouldThrowUnauthorizedException() {
        var securityContext = mock(org.springframework.security.core.context.SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(false);

        org.springframework.security.core.context.SecurityContextHolder
                .setContext(securityContext);

        assertThatThrownBy(() -> authService.getCurrentUser())
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("User is not authenticated");
    }
}
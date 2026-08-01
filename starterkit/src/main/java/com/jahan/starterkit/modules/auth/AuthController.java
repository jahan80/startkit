package com.jahan.starterkit.modules.auth;

import com.jahan.starterkit.modules.auth.dto.LoginRequest;
import com.jahan.starterkit.modules.auth.dto.LoginResponse;
import com.jahan.starterkit.modules.auth.dto.RegisterRequest;
import com.jahan.starterkit.modules.auth.dto.RegisterResponse;
import com.jahan.starterkit.modules.auth.service.AuthService;
import com.jahan.starterkit.modules.user.dto.UserResponseDto;
import com.jahan.starterkit.modules.user.service.UserService;
import com.jahan.starterkit.shared.dto.ApiResponse;
import com.jahan.starterkit.shared.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        return authService.login(request, httpRequest);
    }

    @PostMapping("/register")
    public ApiResponse<RegisterResponse> register(
            @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        return authService.register(request, httpRequest);
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refreshToken(@RequestParam String refreshToken) {
        return authService.refreshToken(refreshToken);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestParam String refreshToken) {
        authService.logout(refreshToken);
        return new ApiResponse<>(true, "Logout successful.", null);
    }

    @GetMapping("/verify")
    public ApiResponse<Void> verifyEmail(@RequestParam String token) {
        return authService.verifyEmail(token);
    }

    @PostMapping("/resend-verification")
    public ApiResponse<Void> resendVerificationEmail(@RequestParam String username) {
        return authService.resendVerificationEmail(username);
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@RequestParam String email) {
        authService.forgotPassword(email);
        return new ApiResponse<>(true, "Password reset email sent successfully.", null);
    }

    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword
    ) {
        authService.resetPassword(token, newPassword, confirmPassword);
        return new ApiResponse<>(true, "Password reset successfully.", null);
    }

    @GetMapping("/me")
    public ApiResponse<UserResponseDto> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new BusinessException("User is not authenticated");
        }

        String username = authentication.getName();
        UserResponseDto userProfile = userService.getUserProfile(username);

        return new ApiResponse<>(true, "User profile fetched successfully.", userProfile);
    }
    // ================================================================
//  OTP VERIFICATION ENDPOINTS
// ================================================================

    /**
     * درخواست OTP برای تایید ایمیل
     */
    @PostMapping("/request-otp")
    public ApiResponse<Void> requestOtp(@RequestParam String username) {
        return authService.requestOtp(username);
    }

    /**
     * تایید ایمیل با OTP
     */
    @PostMapping("/verify-otp")
    public ApiResponse<Void> verifyWithOtp(
            @RequestParam String username,
            @RequestParam String otpCode
    ) {
        return authService.verifyWithOtp(username, otpCode);
    }
}
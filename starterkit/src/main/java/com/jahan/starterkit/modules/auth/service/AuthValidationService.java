package com.jahan.starterkit.modules.auth.service;

import com.jahan.starterkit.modules.auth.dto.LoginRequest;
import com.jahan.starterkit.modules.auth.dto.RegisterRequest;
import com.jahan.starterkit.shared.exception.BadRequestException;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class AuthValidationService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final String USERNAME_PATTERN = "^[a-zA-Z0-9._-]{" + MIN_USERNAME_LENGTH + "," + MAX_USERNAME_LENGTH + "}$";

    // ================================================================
    //  PUBLIC VALIDATION METHODS
    // ================================================================

    public void validateLogin(LoginRequest request) {
        if (request == null) {
            throw new BadRequestException("Request is required");
        }

        String username = request.getUsername();
        if (username == null || username.isBlank()) {
            throw new BadRequestException("Username is required");
        }

        validateUsernameFormat(username);

        String password = request.getPassword();
        if (password == null || password.isBlank()) {
            throw new BadRequestException("Password is required");
        }

        validatePasswordLength(password);
    }

    public void validateRegister(RegisterRequest request) {
        if (request == null) {
            throw new BadRequestException("Request is required");
        }

        String username = request.getUsername();
        if (username == null || username.isBlank()) {
            throw new BadRequestException("Username is required");
        }

        validateUsernameFormat(username);

        String email = request.getEmail();
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email is required");
        }

        if (!Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$").matcher(email).matches()) {
            throw new BadRequestException("Invalid email format");
        }

        String password = request.getPassword();
        if (password == null || password.isBlank()) {
            throw new BadRequestException("Password is required");
        }

        validatePasswordLength(password);

        String passwordConfirmation = request.getPasswordConfirmation();
        if (passwordConfirmation == null || passwordConfirmation.isBlank()) {
            throw new BadRequestException("Password confirmation is required");
        }

        if (!password.equals(passwordConfirmation)) {
            throw new BadRequestException("Passwords do not match");
        }
    }

    // ================================================================
    //  INDIVIDUAL VALIDATION METHODS
    // ================================================================

    public void validateUsernameFormat(String username) {
        if (username.length() < MIN_USERNAME_LENGTH || username.length() > MAX_USERNAME_LENGTH) {
            throw new BadRequestException(
                    String.format("Username must be between %d and %d characters long",
                            MIN_USERNAME_LENGTH, MAX_USERNAME_LENGTH)
            );
        }

        Pattern pattern = Pattern.compile(USERNAME_PATTERN);
        if (!pattern.matcher(username).matches()) {
            throw new BadRequestException(
                    "Username can only contain letters, numbers, dots, underscores, and hyphens"
            );
        }
    }

    public void validatePasswordLength(String password) {
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new BadRequestException(
                    String.format("Password must be at least %d characters long", MIN_PASSWORD_LENGTH)
            );
        }
    }

    public void validatePasswordsMatch(String password, String confirmation) {  // ← اضافه شد
        if (confirmation == null || confirmation.isBlank()) {
            throw new BadRequestException("Password confirmation is required");
        }

        if (!password.equals(confirmation)) {
            throw new BadRequestException("Passwords do not match");
        }
    }

    public void validateEmailFormat(String email) {
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email is required");
        }

        if (!Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$").matcher(email).matches()) {
            throw new BadRequestException("Invalid email format");
        }
    }
}
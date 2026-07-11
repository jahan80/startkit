package com.jahan.starterkit.modules.auth.service;

import com.jahan.starterkit.modules.auth.dto.LoginRequest;
import com.jahan.starterkit.modules.auth.dto.LoginResponse;
import com.jahan.starterkit.modules.auth.dto.RegisterResponse;
import com.jahan.starterkit.modules.user.entity.User;
import com.jahan.starterkit.modules.user.repository.UserRepository;
import com.jahan.starterkit.shared.dto.ApiResponse;
import com.jahan.starterkit.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.jahan.starterkit.modules.auth.dto.RegisterRequest;

@Service
public class AuthService {

    public ApiResponse<LoginResponse> login(LoginRequest request) {
        ApiResponse<LoginResponse> response = new ApiResponse<>();
        validateLogin(request);
        String username = request.getUsername();
        String password = request.getPassword();

        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isEmpty()) {
            throw new BusinessException("Invalid username or password.");
        }
        User user = userOptional.get();
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("Invalid username or password.");
        }

        response.setSuccess(true);
        response.setMessage("Login successful.");
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setUsername(user.getUsername());

        response.setData(loginResponse);
        response.setTimestamp(LocalDateTime.now());
        return response;

    }


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private void validateLogin(LoginRequest request) {

        if (request == null) {
            throw new BusinessException("Request is required");

        }
        String username = request.getUsername();
        if (username == null || username.isBlank()) {
            throw new BusinessException("Username is required");

        }
        String password = request.getPassword();
        if (password == null || password.isBlank()) {
            throw new BusinessException("Password is required");
        }
    }

    public ApiResponse<RegisterResponse> register(RegisterRequest request) {
        ApiResponse<RegisterResponse> response = new ApiResponse<>();
        validateRegister(request);
        String username = request.getUsername();
        String password = request.getPassword();
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isPresent()) {
            throw new BusinessException("Username already exists.");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
        response.setSuccess(true);
        response.setMessage("Register successful.");
        RegisterResponse registerResponse = new RegisterResponse();
        registerResponse.setUsername(user.getUsername());
        response.setData(registerResponse);
        response.setTimestamp(LocalDateTime.now());

        return response;
    }

    private void validateRegister(RegisterRequest request) {

        if (request == null) {
            throw new BusinessException("Request is required");

        }
        String username = request.getUsername();
        if (username == null || username.isBlank()) {
            throw new BusinessException("Username is required");

        }
        String password = request.getPassword();
        if (password == null || password.isBlank()) {
            throw new BusinessException("Password is required");
        }
    }

}

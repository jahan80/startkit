package com.jahan.starterkit.modules.auth.service;

import com.jahan.starterkit.modules.auth.dto.LoginRequest;
import com.jahan.starterkit.modules.auth.dto.LoginResponse;
import com.jahan.starterkit.modules.auth.dto.RegisterRequest;
import com.jahan.starterkit.modules.auth.dto.RegisterResponse;
import com.jahan.starterkit.modules.auth.jwt.JwtService;
import com.jahan.starterkit.modules.user.entity.User;
import com.jahan.starterkit.modules.user.repository.UserRepository;
import com.jahan.starterkit.shared.dto.ApiResponse;
import com.jahan.starterkit.shared.exception.BusinessException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthService {

    // ===== Fields =====
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // ===== Constructor =====
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager=authenticationManager;
    }

    // ===== Public Methods =====
    public ApiResponse<LoginResponse> login(LoginRequest request) {
        ApiResponse<LoginResponse> response = new ApiResponse<>();
        validateLogin(request);
        String username = request.getUsername();
        String password = request.getPassword();


      //Optional<User> userOptional = userRepository.findByUsername(username);
      //if (userOptional.isEmpty()) {
      //    throw new BusinessException("Invalid username or password.");
      //}
      //User user = userOptional.get();
      //if (!passwordEncoder.matches(password, user.getPassword())) {
      //    throw new BusinessException("Invalid username or password.");
      //}
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                username,
                                password
                        )
                );
        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        String token = jwtService.generateToken(userDetails);
        response.setSuccess(true);
        response.setMessage("Login successful.");
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setUsername(userDetails.getUsername());
        loginResponse.setToken(token);

        response.setData(loginResponse);
        response.setTimestamp(LocalDateTime.now());
        return response;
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

    // ===== Private Methods =====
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
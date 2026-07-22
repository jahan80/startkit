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
import com.jahan.starterkit.modules.audit.dto.AuditLogRequest;
import com.jahan.starterkit.modules.audit.enums.AuditAction;
import com.jahan.starterkit.modules.audit.service.AuditLogService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AuthService {

    private static final Logger log =
            LoggerFactory.getLogger(AuthService.class);


    // ===== Fields =====
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditLogService auditLogService;

    // ===== Constructor =====
    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            AuditLogService auditLogService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.auditLogService = auditLogService;
    }

    // ===== Public Methods =====

    public ApiResponse<LoginResponse> login(LoginRequest request) {


        log.info("========== LOGIN START ==========");

        validateLogin(request);

        String username = request.getUsername();
        String password = request.getPassword();

        log.info("Username = {}", username);

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                username,
                                password
                        )
                );

        log.info("Authentication successful");

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        log.info("UserDetails loaded : {}", userDetails.getUsername());

        String token = jwtService.generateToken(userDetails);
        log.info("JWT generated successfully");

        User user = userRepository
                .findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new BusinessException("User not found."));

        AuditLogRequest audit = new AuditLogRequest();

        audit.setUserId(user.getId());
        audit.setUsername(user.getUsername());
        audit.setAction(AuditAction.LOGIN);
        audit.setEntityName("User");
        audit.setEntityId(user.getId());
        audit.setDescription("User logged in successfully");
        audit.setIpAddress("127.0.0.1");
        audit.setHttpMethod("POST");
        audit.setEndpoint("/auth/login");
        audit.setSuccess(true);

        auditLogService.log(audit);

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setUsername(userDetails.getUsername());
        loginResponse.setToken(token);

        ApiResponse<LoginResponse> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage("Login successful.");
        response.setData(loginResponse);
        response.setTimestamp(LocalDateTime.now());

        log.info("========== LOGIN END ==========");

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
package com.jahan.starterkit.modules.auth;

import com.jahan.starterkit.modules.auth.dto.LoginRequest;
import com.jahan.starterkit.modules.auth.dto.LoginResponse;
import com.jahan.starterkit.modules.auth.dto.RegisterRequest;
import com.jahan.starterkit.modules.auth.dto.RegisterResponse;
import com.jahan.starterkit.modules.auth.service.AuthService;
import com.jahan.starterkit.shared.dto.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    // ===== Fields =====
    private final AuthService authService;

    // ===== Constructor =====
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ===== Public Methods =====
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public ApiResponse<RegisterResponse> register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @GetMapping("/me")
    public String me() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();



        if (authentication != null) {

        }

        return "You are authenticated.";
    }
    }


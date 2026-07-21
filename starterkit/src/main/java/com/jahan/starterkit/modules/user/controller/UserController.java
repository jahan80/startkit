package com.jahan.starterkit.modules.user.controller;

import com.jahan.starterkit.modules.user.dto.UserResponseDto;
import com.jahan.starterkit.modules.user.service.UserService;
import com.jahan.starterkit.shared.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UserController {

    // ===== Fields =====

    private final UserService userService;

    // ===== Constructor =====

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ===== Public Methods =====

    @GetMapping("/users")
    public ApiResponse<List<UserResponseDto>> getAllUsers() {

        return new ApiResponse<>(
                true,
                "Users fetched successfully.",
                userService.getAllUsers()
        );

    }

}
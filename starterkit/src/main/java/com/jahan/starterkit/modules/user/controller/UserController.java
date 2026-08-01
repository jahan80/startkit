package com.jahan.starterkit.modules.user.controller;

import com.jahan.starterkit.modules.user.dto.UserResponseDto;
import com.jahan.starterkit.modules.user.service.UserService;
import com.jahan.starterkit.shared.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")  // ← اضافه شد
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping  // ← مسیر دیگر نیاز به /users ندارد چون در @RequestMapping است
    public ApiResponse<List<UserResponseDto>> getAllUsers() {
        return new ApiResponse<>(
                true,
                "Users fetched successfully.",
                userService.getAllUsers()
        );
    }
}
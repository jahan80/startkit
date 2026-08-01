package com.jahan.starterkit.modules.user.service;

import com.jahan.starterkit.modules.user.dto.UserResponseDto;
import com.jahan.starterkit.modules.user.entity.User;
import com.jahan.starterkit.modules.user.repository.UserRepository;
import com.jahan.starterkit.shared.exception.BusinessException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponseDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(user -> new UserResponseDto(user.getId(), user.getUsername()))
                .toList();
    }

    // ===== متد جدید برای پیدا کردن کاربر با username =====
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("User not found"));
    }

    // ===== متد جدید برای تبدیل User به UserResponseDto =====
    public UserResponseDto getUserProfile(String username) {
        User user = findByUsername(username);
        return new UserResponseDto(user.getId(), user.getUsername());
    }
}
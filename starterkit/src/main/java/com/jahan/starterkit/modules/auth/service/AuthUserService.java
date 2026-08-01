package com.jahan.starterkit.modules.auth.service;

import com.jahan.starterkit.modules.user.entity.User;
import com.jahan.starterkit.modules.user.repository.UserRepository;
import com.jahan.starterkit.shared.exception.ConflictException;
import com.jahan.starterkit.shared.exception.ResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthUserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ===== Find Methods =====

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User findByRefreshToken(String refreshToken) {
        return userRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    // ===== Check Methods =====

    public void checkUsernameExists(String username) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new ConflictException("Username already exists.");
        }
    }

    public void checkEmailExists(String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ConflictException("Email already registered.");
        }
    }

    // ===== Save/Update Methods =====

    @Transactional
    public User createUser(String username, String email, String rawPassword) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setVerified(false);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    @Transactional
    public void verifyUser(User user) {
        user.setVerified(true);
        userRepository.save(user);
    }

    @Transactional
    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // ===== متد updateUser - اضافه شد =====

    @Transactional
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    // ===== متدهای کمکی =====

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
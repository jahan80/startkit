package com.jahan.starterkit.modules.user.service;

import com.jahan.starterkit.modules.user.dto.UserResponseDto;
import com.jahan.starterkit.modules.user.entity.User;
import com.jahan.starterkit.modules.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    // ===== Fields =====

    private final UserRepository userRepository;

    // ===== Constructor =====

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ===== Public Methods =====

    public List<UserResponseDto> getAllUsers() {

        List<User> users = userRepository.findAll();

        return users.stream()
                .map(user -> new UserResponseDto(
                        user.getId(),
                        user.getUsername()

                ))
                .toList();

    }

}
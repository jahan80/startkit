package com.jahan.starterkit.modules.user.repository;

import com.jahan.starterkit.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByRefreshToken(String refreshToken);  // ← اضافه شد

    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}
package com.jahan.starterkit.modules.auth.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "ZmY4NTE5ZjJkZGM2NWE5YjA5NjNkY2QwYzEwYjQ4ZTY0NzY4ZjM5NGYzNWI2YjViZjJjYzY2NWMzNGEzNTNhYw==");
        ReflectionTestUtils.setField(jwtService, "expiration", 3600000L);
        ReflectionTestUtils.setField(jwtService, "refreshExpiration", 604800000L);

        userDetails = User.builder()
                .username("testuser")
                .password("password")
                .authorities(new ArrayList<>())
                .build();
    }

    @Test
    void generateToken_ShouldReturnValidToken() {
        // Act
        String token = jwtService.generateToken(userDetails);

        // Assert
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3); // JWT format: header.payload.signature
    }

    @Test
    void extractUsername_ShouldReturnCorrectUsername() {
        // Arrange
        String token = jwtService.generateToken(userDetails);

        // Act
        String username = jwtService.extractUsername(token);

        // Assert
        assertThat(username).isEqualTo("testuser");
    }

    @Test
    void isTokenValid_WithValidToken_ShouldReturnTrue() {
        // Arrange
        String token = jwtService.generateToken(userDetails);

        // Act
        boolean isValid = jwtService.isTokenValid(token, userDetails);

        // Assert
        assertThat(isValid).isTrue();
    }

    @Test
    void isTokenValid_WithInvalidToken_ShouldReturnFalse() {
        // Act
        boolean isValid = jwtService.isTokenValid("invalid-token", userDetails);

        // Assert
        assertThat(isValid).isFalse();
    }

    @Test
    void generateRefreshToken_ShouldReturnValidToken() {
        // Act
        String token = jwtService.generateRefreshToken(userDetails);

        // Assert
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    void validateRefreshToken_WithValidToken_ShouldReturnTrue() {
        // Arrange
        String token = jwtService.generateRefreshToken(userDetails);

        // Act
        boolean isValid = jwtService.validateRefreshToken(token);

        // Assert
        assertThat(isValid).isTrue();
    }

    @Test
    void validateRefreshToken_WithExpiredToken_ShouldReturnFalse() {
        // Act
        boolean isValid = jwtService.validateRefreshToken("expired-token");

        // Assert
        assertThat(isValid).isFalse();
    }
}
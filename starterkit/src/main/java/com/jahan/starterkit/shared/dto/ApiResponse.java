package com.jahan.starterkit.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private boolean success;

    private String message;

    private T data;

    private LocalDateTime timestamp;

    // ===== Success =====

    public ApiResponse(
            boolean success,
            String message,
            T data
    ) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    // ===== Message Only =====

    public ApiResponse(
            boolean success,
            String message
    ) {
        this.success = success;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

}
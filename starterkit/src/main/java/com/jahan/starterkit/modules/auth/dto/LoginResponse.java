package com.jahan.starterkit.modules.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {
    private String username;
    private String token;
    private String refreshToken;  // ← اضافه شد
}
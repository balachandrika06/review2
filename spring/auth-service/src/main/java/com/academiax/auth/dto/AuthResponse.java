package com.academiax.auth.dto;

import com.academiax.auth.entity.UserAccount;
import java.util.Map;

public record AuthResponse(String token, Map<String, String> user) {
    public static AuthResponse from(String token, UserAccount account) {
        return new AuthResponse(token, Map.of(
                "id", account.id(),
                "name", account.name(),
                "email", account.email(),
                "role", account.role()));
    }
}


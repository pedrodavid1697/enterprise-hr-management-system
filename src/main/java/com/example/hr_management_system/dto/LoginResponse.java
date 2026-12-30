package com.example.hr_management_system.dto;

public record LoginResponse(
        String accessToken,

        String tokenType,

        long expiresIn
) {
}

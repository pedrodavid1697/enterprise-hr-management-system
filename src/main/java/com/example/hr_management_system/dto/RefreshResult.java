package com.example.hr_management_system.dto;

public record RefreshResult(
        boolean successful,
        AuthTokenResponse tokens
) {
    public static RefreshResult success(AuthTokenResponse tokens) {
        return new RefreshResult(true, tokens);
    }

    public static RefreshResult failure() {
        return new RefreshResult(false, null);
    }
}

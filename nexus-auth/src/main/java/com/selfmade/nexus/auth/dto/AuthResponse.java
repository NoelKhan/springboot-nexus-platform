package com.selfmade.nexus.auth.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserInfo user
) {
    public record UserInfo(String id, String username, String email, String displayName) {}
}

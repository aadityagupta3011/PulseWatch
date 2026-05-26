package com.pulsewatch.api.dto.auth;

import java.util.List;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long expiresInSeconds,
        String email,
        String fullName,
        List<String> roles) {
}

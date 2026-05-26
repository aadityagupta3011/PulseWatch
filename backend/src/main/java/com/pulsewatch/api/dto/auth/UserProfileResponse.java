package com.pulsewatch.api.dto.auth;

import java.util.List;

public record UserProfileResponse(
        String email,
        String fullName,
        List<String> roles) {
}

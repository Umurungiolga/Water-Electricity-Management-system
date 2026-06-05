package com.wasac.billing.dto.auth;

import java.util.Set;

public record AuthResponse(
        String token,
        String tokenType,
        Long userId,
        String email,
        String fullName,
        Set<String> roles
) {
}

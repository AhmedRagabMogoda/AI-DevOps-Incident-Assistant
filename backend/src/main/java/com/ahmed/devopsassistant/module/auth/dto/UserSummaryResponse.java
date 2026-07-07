package com.ahmed.devopsassistant.module.auth.dto;

import com.ahmed.devopsassistant.module.user.entity.User;
import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String email,
        String fullName,
        String role
) {
    public static UserSummaryResponse from(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name());
    }
}

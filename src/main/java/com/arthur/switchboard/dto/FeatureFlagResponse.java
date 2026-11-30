package com.arthur.switchboard.dto;

import java.time.LocalDateTime;

public record FeatureFlagResponse(
        Long id,
        String name,
        String flagKey,
        String description,
        boolean enabled,
        int rolloutPercentage,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

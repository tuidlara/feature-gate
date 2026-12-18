package com.arthur.switchboard.dto;

public record FeatureFlagCache(
        boolean enabled,
        int rolloutPercentage
) {}
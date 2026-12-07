package com.arthur.switchboard.dto;

public record FeatureFlagEvaluationResponse(
        String flagKey,
        boolean enabled
) {

}

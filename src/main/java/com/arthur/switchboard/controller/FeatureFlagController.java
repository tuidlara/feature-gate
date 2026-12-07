package com.arthur.switchboard.controller;

import com.arthur.switchboard.dto.FeatureFlagEvaluationResponse;
import com.arthur.switchboard.dto.FeatureFlagRequest;
import com.arthur.switchboard.dto.FeatureFlagResponse;
import com.arthur.switchboard.dto.FeatureFlagUpdateRequest;
import com.arthur.switchboard.service.FeatureFlagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class FeatureFlagController {

    private final FeatureFlagService featureFlagService;


    public FeatureFlagController(FeatureFlagService featureFlagService) {
        this.featureFlagService = featureFlagService;
    }

    @PostMapping("/applications/{applicationId}/flags")
    @ResponseStatus(HttpStatus.CREATED)
    public FeatureFlagResponse createFeatureFlag(
            @PathVariable Long applicationId,
            @Valid @RequestBody FeatureFlagRequest request) {
        return featureFlagService.createFeatureFlag(applicationId, request);
    }

    @GetMapping("/applications/{applicationId}/flags/{flagKey}")
    public FeatureFlagResponse getFeatureFlagByKey(
            @PathVariable Long applicationId,
            @PathVariable String flagKey) {
        return featureFlagService.getFeatureFlagByKey(applicationId, flagKey);
    }

    @PutMapping("/applications/{applicationId}/flags/{flagKey}")
    public FeatureFlagResponse updateFeatureFlag(
            @PathVariable Long applicationId,
            @PathVariable String flagKey,
            @Valid @RequestBody FeatureFlagUpdateRequest request) {
        return featureFlagService.updateFeatureFlag(applicationId, flagKey, request);
    }

    @GetMapping("/applications/{applicationId}/flags")
    public List<FeatureFlagResponse> getAllFeatureFlags(
            @PathVariable Long applicationId) {
        return featureFlagService.getAllFeatureFlags(applicationId);
    }

    @GetMapping("/applications/{applicationId}/flags/{flagKey}/evaluate")
    public FeatureFlagEvaluationResponse evaluateFeatureFlag(
            @PathVariable Long applicationId,
            @PathVariable String flagKey,
            @RequestParam String userId) {

        boolean enabled = featureFlagService.evaluateFeatureFlag(
                applicationId, flagKey, userId
        );

        return new FeatureFlagEvaluationResponse(flagKey, enabled);
    }
}

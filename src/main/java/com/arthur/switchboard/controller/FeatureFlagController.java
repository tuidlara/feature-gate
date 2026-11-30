package com.arthur.switchboard.controller;

import com.arthur.switchboard.dto.FeatureFlagRequest;
import com.arthur.switchboard.dto.FeatureFlagResponse;
import com.arthur.switchboard.dto.FeatureFlagUpdateRequest;
import com.arthur.switchboard.service.FeatureFlagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/flags")
public class FeatureFlagController {

    private final FeatureFlagService featureFlagService;


    public FeatureFlagController(FeatureFlagService featureFlagService) {
        this.featureFlagService = featureFlagService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FeatureFlagResponse createFeatureFlag(@Valid @RequestBody FeatureFlagRequest request) {
        return featureFlagService.createFeatureFlag(request);
    }

    @GetMapping("/{flagKey}")
    public FeatureFlagResponse getFeatureFlagByKey(@PathVariable String flagKey) {
        return featureFlagService.getFeatureFlagByKey(flagKey);
    }

    @PutMapping("/{flagKey}")
    public FeatureFlagResponse updateFeatureFlag(@PathVariable String flagKey, @Valid @RequestBody FeatureFlagUpdateRequest request) {
        return featureFlagService.updateFeatureFlag(flagKey, request);
    }
}

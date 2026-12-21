package com.arthur.switchboard.controller;

import com.arthur.switchboard.dto.FeatureFlagEvaluationResponse;
import com.arthur.switchboard.dto.FeatureFlagRequest;
import com.arthur.switchboard.dto.FeatureFlagResponse;
import com.arthur.switchboard.dto.FeatureFlagUpdateRequest;
import com.arthur.switchboard.security.ApplicationContext;
import com.arthur.switchboard.service.FeatureFlagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Feature Flags", description = "Feature flag management and evaluation")
public class FeatureFlagController {

    private final FeatureFlagService featureFlagService;

    public FeatureFlagController(FeatureFlagService featureFlagService) {
        this.featureFlagService = featureFlagService;
    }

    @PostMapping("/applications/{applicationId}/flags")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create feature flag",
            description = "Creates a feature flag for a specific application.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Feature flag created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Application not found"),
            @ApiResponse(responseCode = "409", description = "Feature flag already exists")
    })
    public FeatureFlagResponse createFeatureFlag(
            @PathVariable Long applicationId,
            @Valid @RequestBody FeatureFlagRequest request) {
        return featureFlagService.createFeatureFlag(applicationId, request);
    }

    @GetMapping("/applications/{applicationId}/flags/{flagKey}")
    @Operation(
            summary = "Get feature flag",
            description = "Retrieves a feature flag by its key.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Feature flag retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Application or feature flag not found")
    })
    public FeatureFlagResponse getFeatureFlagByKey(
            @PathVariable Long applicationId,
            @PathVariable String flagKey) {
        return featureFlagService.getFeatureFlagByKey(applicationId, flagKey);
    }

    @PutMapping("/applications/{applicationId}/flags/{flagKey}")
    @Operation(
            summary = "Update feature flag",
            description = "Updates an existing feature flag.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Feature flag updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Application or feature flag not found")
    })
    public FeatureFlagResponse updateFeatureFlag(
            @PathVariable Long applicationId,
            @PathVariable String flagKey,
            @Valid @RequestBody FeatureFlagUpdateRequest request) {
        return featureFlagService.updateFeatureFlag(applicationId, flagKey, request);
    }

    @DeleteMapping("/applications/{applicationId}/flags/{flagKey}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete feature flag",
            description = "Deletes a feature flag from an application.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Feature flag deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Application or feature flag not found")
    })
    public void deleteFeatureFlag(
            @PathVariable Long applicationId,
            @PathVariable String flagKey) {
        featureFlagService.deleteFeatureFlag(applicationId, flagKey);
    }

    @GetMapping("/applications/{applicationId}/flags")
    @Operation(
            summary = "List feature flags",
            description = "Retrieves all feature flags belonging to an application.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Feature flags retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Application not found")
    })
    public List<FeatureFlagResponse> getAllFeatureFlags(
            @PathVariable Long applicationId) {
        return featureFlagService.getAllFeatureFlags(applicationId);
    }

    @GetMapping("/flags/{flagKey}/evaluate")
    @Operation(
            summary = "Evaluate feature flag",
            description = "Evaluates whether a feature flag is enabled for a specific user.",
            security = @SecurityRequirement(name = "apiKeyAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Feature flag evaluated successfully"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid API key"),
            @ApiResponse(responseCode = "404", description = "Feature flag not found")
    })
    public FeatureFlagEvaluationResponse evaluateFeatureFlag(
            @PathVariable String flagKey,
            @RequestParam String userId) {

        Long applicationId = ApplicationContext.get().getId();

        boolean enabled = featureFlagService.evaluateFeatureFlag(
                applicationId, flagKey, userId
        );

        return new FeatureFlagEvaluationResponse(flagKey, enabled);
    }
}

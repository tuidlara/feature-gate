package com.arthur.switchboard.service;

import com.arthur.switchboard.dto.FeatureFlagRequest;
import com.arthur.switchboard.dto.FeatureFlagResponse;
import com.arthur.switchboard.entity.FeatureFlag;
import com.arthur.switchboard.repository.FeatureFlagRepository;
import org.springframework.stereotype.Service;

@Service
public class FeatureFlagService {

    private final FeatureFlagRepository featureFlagRepository;

    public FeatureFlagService(FeatureFlagRepository featureFlagRepository) {
        this.featureFlagRepository = featureFlagRepository;
    }

    public FeatureFlagResponse createFeatureFlag(FeatureFlagRequest request) {

        if (featureFlagRepository.findByFlagKey(request.flagKey()).isPresent()) {
            throw new IllegalArgumentException(
                    "Já existe uma feature flag com essa key."
            );
        }

        FeatureFlag featureFlag = new FeatureFlag();

        featureFlag.setName(request.name());
        featureFlag.setFlagKey(request.flagKey());
        featureFlag.setDescription(request.description());
        featureFlag.setRolloutPercentage(request.rolloutPercentage());

        FeatureFlag savedFeatureFlag = featureFlagRepository.save(featureFlag);

        return new FeatureFlagResponse(
                savedFeatureFlag.getId(),
                savedFeatureFlag.getName(),
                savedFeatureFlag.getFlagKey(),
                savedFeatureFlag.getDescription(),
                savedFeatureFlag.isEnabled(),
                savedFeatureFlag.getRolloutPercentage(),
                savedFeatureFlag.getCreatedAt(),
                savedFeatureFlag.getUpdatedAt()
        );
    }
}

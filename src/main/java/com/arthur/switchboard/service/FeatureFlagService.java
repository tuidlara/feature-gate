package com.arthur.switchboard.service;

import com.arthur.switchboard.dto.FeatureFlagRequest;
import com.arthur.switchboard.dto.FeatureFlagResponse;
import com.arthur.switchboard.dto.FeatureFlagUpdateRequest;
import com.arthur.switchboard.entity.FeatureFlag;
import com.arthur.switchboard.exception.FeatureFlagAlreadyExistsException;
import com.arthur.switchboard.exception.FeatureFlagNotFoundException;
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
            throw new FeatureFlagAlreadyExistsException(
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

    public FeatureFlagResponse getFeatureFlagByKey(String flagKey) {

        FeatureFlag featureFlag = featureFlagRepository.findByFlagKey(flagKey)
                .orElseThrow(() -> new FeatureFlagNotFoundException(
                        "Feature flag não encontrada."
                ));

        return new FeatureFlagResponse(
                featureFlag.getId(),
                featureFlag.getName(),
                featureFlag.getFlagKey(),
                featureFlag.getDescription(),
                featureFlag.isEnabled(),
                featureFlag.getRolloutPercentage(),
                featureFlag.getCreatedAt(),
                featureFlag.getUpdatedAt()
        );
    }

    public FeatureFlagResponse updateFeatureFlag(String flagKey, FeatureFlagUpdateRequest request) {

        FeatureFlag featureFlag = featureFlagRepository.findByFlagKey(flagKey)
                .orElseThrow(() -> new FeatureFlagNotFoundException(
                        "Feature flag não encontrada: " + flagKey
                ));

        featureFlag.setName(request.name());
        featureFlag.setDescription(request.description());
        featureFlag.setEnabled(request.enabled());
        featureFlag.setRolloutPercentage(request.rolloutPercentage());

        FeatureFlag updatedFeatureFlag = featureFlagRepository.save(featureFlag);

        return new FeatureFlagResponse(
                updatedFeatureFlag.getId(),
                updatedFeatureFlag.getName(),
                updatedFeatureFlag.getFlagKey(),
                updatedFeatureFlag.getDescription(),
                updatedFeatureFlag.isEnabled(),
                updatedFeatureFlag.getRolloutPercentage(),
                updatedFeatureFlag.getCreatedAt(),
                updatedFeatureFlag.getUpdatedAt()
        );
    }
}

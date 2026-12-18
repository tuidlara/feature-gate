package com.arthur.switchboard.service;

import com.arthur.switchboard.dto.FeatureFlagCache;
import com.arthur.switchboard.dto.FeatureFlagRequest;
import com.arthur.switchboard.dto.FeatureFlagResponse;
import com.arthur.switchboard.dto.FeatureFlagUpdateRequest;
import com.arthur.switchboard.entity.Application;
import com.arthur.switchboard.entity.FeatureFlag;
import com.arthur.switchboard.exception.ApplicationNotFoundException;
import com.arthur.switchboard.exception.FeatureFlagAlreadyExistsException;
import com.arthur.switchboard.exception.FeatureFlagNotFoundException;
import com.arthur.switchboard.repository.ApplicationRepository;
import com.arthur.switchboard.repository.FeatureFlagRepository;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import java.util.List;

@Service
public class FeatureFlagService {

    private final FeatureFlagRepository featureFlagRepository;
    private final ApplicationRepository applicationRepository;
    private final FeatureFlagCacheService featureFlagCacheService;

    public FeatureFlagService(
            FeatureFlagRepository featureFlagRepository,
            ApplicationRepository applicationRepository, FeatureFlagCacheService featureFlagCacheService
    ) {
        this.featureFlagRepository = featureFlagRepository;
        this.applicationRepository = applicationRepository;
        this.featureFlagCacheService = featureFlagCacheService;
    }

    private FeatureFlag findFeatureFlag(Long applicationId, String flagKey) {
        return featureFlagRepository
                .findByApplication_IdAndFlagKey(applicationId, flagKey)
                .orElseThrow(() -> new FeatureFlagNotFoundException(
                        "Feature flag não encontrada: " + flagKey
                ));
    }

    @Cacheable(value = "featureFlags", key = "#applicationId + ':' + #flagKey")
    public FeatureFlag getCachedFeatureFlag(Long applicationId, String flagKey) {
        return findFeatureFlag(applicationId, flagKey);
    }

    public FeatureFlagResponse createFeatureFlag(
            Long applicationId,
            FeatureFlagRequest request) {

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException(
                        "Aplicação não encontrada: " + applicationId
                ));

        if (featureFlagRepository.existsByApplication_IdAndFlagKey(
                applicationId, request.flagKey())) {
            throw new FeatureFlagAlreadyExistsException(
                    "Já existe uma feature flag com essa key nessa aplicação."
            );
        }

        FeatureFlag featureFlag = new FeatureFlag();

        featureFlag.setApplication(application);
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

    public FeatureFlagResponse getFeatureFlagByKey(
            Long applicationId,
            String flagKey) {

        FeatureFlag featureFlag = featureFlagRepository
                .findByApplication_IdAndFlagKey(applicationId, flagKey)
                .orElseThrow(() -> new FeatureFlagNotFoundException(
                        "Feature flag não encontrada: " + flagKey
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

    @CacheEvict(value = "featureFlags", key = "#applicationId + ':' + #flagKey")
    public FeatureFlagResponse updateFeatureFlag(
            Long applicationId,
            String flagKey,
            FeatureFlagUpdateRequest request) {

        FeatureFlag featureFlag = featureFlagRepository
                .findByApplication_IdAndFlagKey(applicationId, flagKey)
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

    @CacheEvict(value = "featureFlags", key = "#applicationId + ':' + #flagKey")
    public void deleteFeatureFlag(Long applicationId, String flagKey) {
        FeatureFlag featureFlag = featureFlagRepository
                .findByApplication_IdAndFlagKey(applicationId, flagKey)
                .orElseThrow(() -> new FeatureFlagNotFoundException(
                        "Feature flag não encontrada: " + flagKey
                ));

        featureFlagRepository.delete(featureFlag);
    }

    public List<FeatureFlagResponse> getAllFeatureFlags(Long applicationId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApplicationNotFoundException(
                    "Aplicação não encontrada: " + applicationId
            );
        }

        return featureFlagRepository.findAllByApplication_Id(applicationId)
                .stream()
                .map(featureFlag -> new FeatureFlagResponse(
                        featureFlag.getId(),
                        featureFlag.getName(),
                        featureFlag.getFlagKey(),
                        featureFlag.getDescription(),
                        featureFlag.isEnabled(),
                        featureFlag.getRolloutPercentage(),
                        featureFlag.getCreatedAt(),
                        featureFlag.getUpdatedAt()
                ))
                .toList();
    }

    public boolean evaluateFeatureFlag(Long applicationId, String flagKey, String userId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApplicationNotFoundException(
                    "Aplicação não encontrada: " + applicationId
            );
        }

        FeatureFlagCache featureFlag = featureFlagCacheService
                .getCachedFeatureFlag(applicationId, flagKey);

        if (!featureFlag.enabled()) {
            return false;
        }

        int userPercentage = Math.floorMod(
                (userId + flagKey).hashCode(),
                100
        );

        return userPercentage < featureFlag.rolloutPercentage();
    }

}

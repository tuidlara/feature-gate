package com.arthur.switchboard.service;

import com.arthur.switchboard.dto.FeatureFlagCache;
import com.arthur.switchboard.entity.FeatureFlag;
import com.arthur.switchboard.exception.FeatureFlagNotFoundException;
import com.arthur.switchboard.repository.FeatureFlagRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class FeatureFlagCacheService {

    private final FeatureFlagRepository featureFlagRepository;

    public FeatureFlagCacheService(FeatureFlagRepository featureFlagRepository) {
        this.featureFlagRepository = featureFlagRepository;
    }

    // busca a feature flag no redis, caso nao esteja no cache, consulta o postgres e armazena o resultado no redis
    @Cacheable(value = "featureFlags", key = "#applicationId + ':' + #flagKey")
    public FeatureFlagCache getCachedFeatureFlag(Long applicationId, String flagKey) {
        FeatureFlag featureFlag = featureFlagRepository
                .findByApplication_IdAndFlagKey(applicationId, flagKey)
                .orElseThrow(() -> new FeatureFlagNotFoundException(
                        "Feature flag não encontrada: " + flagKey
                ));

        return new FeatureFlagCache(
                featureFlag.isEnabled(),
                featureFlag.getRolloutPercentage()
        );
    }
}
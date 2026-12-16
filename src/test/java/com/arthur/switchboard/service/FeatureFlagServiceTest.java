package com.arthur.switchboard.service;

import com.arthur.switchboard.entity.FeatureFlag;
import com.arthur.switchboard.exception.ApplicationNotFoundException;
import com.arthur.switchboard.exception.FeatureFlagNotFoundException;
import com.arthur.switchboard.repository.ApplicationRepository;
import com.arthur.switchboard.repository.FeatureFlagRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeatureFlagServiceTest {

    @Mock
    private FeatureFlagRepository featureFlagRepository;

    @Mock
    private ApplicationRepository applicationRepository;

    @InjectMocks
    private FeatureFlagService featureFlagService;

    @Test
    void shouldReturnFalseWhenFeatureFlagIsDisabled() {
        Long applicationId = 1L;
        String flagKey = "new-checkout";
        String userId = "123";

        FeatureFlag featureFlag = new FeatureFlag();
        featureFlag.setEnabled(false);

        when(applicationRepository.existsById(applicationId)).thenReturn(true);
        when(featureFlagRepository.findByApplication_IdAndFlagKey(applicationId, flagKey))
                .thenReturn(Optional.of(featureFlag));

        boolean result = featureFlagService.evaluateFeatureFlag(
                applicationId, flagKey, userId
        );

        assertFalse(result);
    }

    @Test
    void shouldReturnTrueWhenFeatureFlagHas100PercentRollout() {
        Long applicationId = 1L;
        String flagKey = "new-checkout";
        String userId = "123";

        FeatureFlag featureFlag = new FeatureFlag();
        featureFlag.setEnabled(true);
        featureFlag.setRolloutPercentage(100);

        when(applicationRepository.existsById(applicationId)).thenReturn(true);
        when(featureFlagRepository.findByApplication_IdAndFlagKey(applicationId, flagKey))
                .thenReturn(Optional.of(featureFlag));

        boolean result = featureFlagService.evaluateFeatureFlag(
                applicationId, flagKey, userId
        );

        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenRolloutIsZeroPercent() {
        Long applicationId = 1L;
        String flagKey = "new-checkout";
        String userId = "123";

        FeatureFlag featureFlag = new FeatureFlag();
        featureFlag.setEnabled(true);
        featureFlag.setRolloutPercentage(0);

        when(applicationRepository.existsById(applicationId)).thenReturn(true);
        when(featureFlagRepository.findByApplication_IdAndFlagKey(applicationId, flagKey))
                .thenReturn(Optional.of(featureFlag));

        boolean result = featureFlagService.evaluateFeatureFlag(
                applicationId, flagKey, userId
        );

        assertFalse(result);
    }

    @Test
    void shouldReturnSameResultForSameUser() {
        Long applicationId = 1L;
        String flagKey = "new-checkout";
        String userId = "123";

        FeatureFlag featureFlag = new FeatureFlag();
        featureFlag.setEnabled(true);
        featureFlag.setRolloutPercentage(50);

        when(applicationRepository.existsById(applicationId)).thenReturn(true);
        when(featureFlagRepository.findByApplication_IdAndFlagKey(applicationId, flagKey))
                .thenReturn(Optional.of(featureFlag));

        boolean firstResult = featureFlagService.evaluateFeatureFlag(
                applicationId, flagKey, userId
        );

        boolean secondResult = featureFlagService.evaluateFeatureFlag(
                applicationId, flagKey, userId
        );

        assertEquals(firstResult, secondResult);
    }

    @Test
    void shouldThrowExceptionWhenApplicationDoesNotExist() {
        Long applicationId = 1L;

        when(applicationRepository.existsById(applicationId)).thenReturn(false);

        assertThrows(ApplicationNotFoundException.class, () ->
                featureFlagService.evaluateFeatureFlag(
                        applicationId, "new-checkout", "123"
                )
        );
    }

    @Test
    void shouldThrowExceptionWhenFeatureFlagDoesNotExist() {
        Long applicationId = 1L;
        String flagKey = "new-checkout";

        when(applicationRepository.existsById(applicationId)).thenReturn(true);
        when(featureFlagRepository.findByApplication_IdAndFlagKey(applicationId, flagKey))
                .thenReturn(Optional.empty());

        assertThrows(FeatureFlagNotFoundException.class, () ->
                featureFlagService.evaluateFeatureFlag(
                        applicationId, flagKey, "123"
                )
        );
    }

    @Test
    void shouldNotFindFeatureFlagFromAnotherApplication() {
        Long applicationId = 2L;
        String flagKey = "new-checkout";

        when(applicationRepository.existsById(applicationId)).thenReturn(true);
        when(featureFlagRepository.findByApplication_IdAndFlagKey(applicationId, flagKey))
                .thenReturn(Optional.empty());

        assertThrows(FeatureFlagNotFoundException.class, () ->
                featureFlagService.evaluateFeatureFlag(
                        applicationId, flagKey, "123"
                )
        );

        verify(featureFlagRepository)
                .findByApplication_IdAndFlagKey(applicationId, flagKey);
    }

    @Test
    void shouldDeleteFeatureFlagWhenItExists() {
        Long applicationId = 1L;
        String flagKey = "new-checkout";

        FeatureFlag featureFlag = new FeatureFlag();

        when(featureFlagRepository.findByApplication_IdAndFlagKey(applicationId, flagKey))
                .thenReturn(Optional.of(featureFlag));

        featureFlagService.deleteFeatureFlag(applicationId, flagKey);

        verify(featureFlagRepository).delete(featureFlag);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonexistentFeatureFlag() {
        Long applicationId = 1L;
        String flagKey = "new-checkout";

        when(featureFlagRepository.findByApplication_IdAndFlagKey(applicationId, flagKey))
                .thenReturn(Optional.empty());

        assertThrows(FeatureFlagNotFoundException.class, () ->
                featureFlagService.deleteFeatureFlag(applicationId, flagKey)
        );

        verify(featureFlagRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }
}
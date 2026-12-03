package com.arthur.switchboard.repository;

import com.arthur.switchboard.entity.FeatureFlag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, Long> {

    Optional<FeatureFlag> findByApplication_IdAndFlagKey(
            Long applicationId,
            String flagKey
    );

    boolean existsByApplication_IdAndFlagKey(
            Long applicationId,
            String flagKey
    );

    List<FeatureFlag> findAllByApplication_Id(Long applicationId);
}

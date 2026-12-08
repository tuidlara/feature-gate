package com.arthur.switchboard.repository;

import com.arthur.switchboard.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByName(String name);

    Optional<Application> findByApiKeyHash(String apiKeyHash);
}
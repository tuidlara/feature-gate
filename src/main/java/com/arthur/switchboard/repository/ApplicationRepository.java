package com.arthur.switchboard.repository;

import com.arthur.switchboard.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByName(String name);
}
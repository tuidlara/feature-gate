package com.arthur.switchboard.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany(mappedBy = "application")
    private List<FeatureFlag> featureFlags = new ArrayList<>();

    @Column(nullable = false, unique = true)
    private String apiKeyHash;
}
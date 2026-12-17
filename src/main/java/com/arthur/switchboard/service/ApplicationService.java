package com.arthur.switchboard.service;

import com.arthur.switchboard.dto.ApplicationRequest;
import com.arthur.switchboard.dto.ApplicationResponse;
import com.arthur.switchboard.entity.Application;
import com.arthur.switchboard.exception.ApplicationAlreadyExistsException;
import com.arthur.switchboard.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import java.security.SecureRandom;
import java.util.Base64;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public ApplicationResponse createApplication(ApplicationRequest request) {

        if (applicationRepository.existsByName(request.name())) {
            throw new ApplicationAlreadyExistsException(
                    "Já existe uma aplicação com esse nome: " + request.name()
            );
        }

        byte[] keyBytes = new byte[32];
        secureRandom.nextBytes(keyBytes);

        String apiKey = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(keyBytes);

        String apiKeyHash;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(apiKey.getBytes(StandardCharsets.UTF_8));

            apiKeyHash = Base64.getEncoder().encodeToString(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 não disponível.", e);
        }

        Application application = new Application();
        application.setName(request.name());

        application.setApiKeyHash(apiKeyHash);

        Application savedApplication = applicationRepository.save(application);

        return new ApplicationResponse(
                savedApplication.getId(),
                savedApplication.getName(),
                apiKey
        );
    }

    // Valida a API Key recebida gera seu hash SHA-256
    // e busca no banco a aplicação que ela pertence
    public Application findByApiKey(String apiKey) {
        String apiKeyHash;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(apiKey.getBytes(StandardCharsets.UTF_8));

            apiKeyHash = Base64.getEncoder().encodeToString(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 não disponível.", e);
        }

        return applicationRepository.findByApiKeyHash(apiKeyHash)
                .orElseThrow(() -> new IllegalArgumentException("API Key inválida."));
    }
}
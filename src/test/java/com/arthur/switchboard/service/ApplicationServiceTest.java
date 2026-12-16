package com.arthur.switchboard.service;

import com.arthur.switchboard.dto.ApplicationRequest;
import com.arthur.switchboard.dto.ApplicationResponse;
import com.arthur.switchboard.entity.Application;
import com.arthur.switchboard.exception.ApplicationAlreadyExistsException;
import com.arthur.switchboard.repository.ApplicationRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ApplicationServiceTest {

    @Test
    void shouldCreateApplicationAndGenerateApiKey() {
        ApplicationRepository applicationRepository = mock(ApplicationRepository.class);
        ApplicationService applicationService = new ApplicationService(applicationRepository);

        ApplicationRequest request = new ApplicationRequest("Minha API");

        when(applicationRepository.existsByName("Minha API")).thenReturn(false);

        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> {
                    Application application = invocation.getArgument(0);
                    application.setId(1L);
                    return application;
                });

        ApplicationResponse response = applicationService.createApplication(request);

        assertEquals(1L, response.id());
        assertEquals("Minha API", response.name());
        assertNotNull(response.apiKey());
        assertFalse(response.apiKey().isBlank());

        ArgumentCaptor<Application> captor = ArgumentCaptor.forClass(Application.class);

        verify(applicationRepository).save(captor.capture());

        String storedHash = captor.getValue().getApiKeyHash();

        assertNotEquals(response.apiKey(), storedHash);
        assertEquals(44, storedHash.length());
    }

    @Test
    void shouldThrowExceptionWhenApplicationNameAlreadyExists() {
        ApplicationRepository applicationRepository = mock(ApplicationRepository.class);
        ApplicationService applicationService = new ApplicationService(applicationRepository);

        ApplicationRequest request = new ApplicationRequest("Minha API");

        when(applicationRepository.existsByName("Minha API")).thenReturn(true);

        assertThrows(ApplicationAlreadyExistsException.class, () ->
                applicationService.createApplication(request)
        );

        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    void shouldFindApplicationWhenApiKeyIsValid() {
        ApplicationRepository applicationRepository = mock(ApplicationRepository.class);
        ApplicationService applicationService = new ApplicationService(applicationRepository);

        String apiKey = "chave-valida";

        Application application = new Application();
        application.setId(1L);
        application.setName("Minha API");

        String hash = null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(apiKey.getBytes(StandardCharsets.UTF_8));
            hash = Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            fail("Erro ao gerar hash.");
        }

        when(applicationRepository.findByApiKeyHash(hash))
                .thenReturn(Optional.of(application));

        Application result = applicationService.findByApiKey(apiKey);

        assertEquals(application, result);
        verify(applicationRepository).findByApiKeyHash(hash);
    }

    @Test
    void shouldThrowExceptionWhenApiKeyIsInvalid() {
        ApplicationRepository applicationRepository = mock(ApplicationRepository.class);
        ApplicationService applicationService = new ApplicationService(applicationRepository);

        when(applicationRepository.findByApiKeyHash(anyString()))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                applicationService.findByApiKey("chave-invalida")
        );
    }
}
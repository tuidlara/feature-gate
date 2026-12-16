package com.arthur.switchboard.security;

import com.arthur.switchboard.entity.Application;
import com.arthur.switchboard.service.ApplicationService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class ApiKeyFilterTest {

    @Test
    void shouldReturn401WhenApiKeyIsMissing() throws Exception {
        ApplicationService applicationService = mock(ApplicationService.class);
        ApiKeyFilter apiKeyFilter = new ApiKeyFilter(applicationService);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/flags/new-checkout/evaluate");

        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain filterChain = mock(FilterChain.class);

        apiKeyFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());
        verifyNoInteractions(applicationService);
        verifyNoInteractions(filterChain);
    }

    @Test
    void shouldReturn401WhenApiKeyIsInvalid() throws Exception {
        ApplicationService applicationService = mock(ApplicationService.class);
        ApiKeyFilter apiKeyFilter = new ApiKeyFilter(applicationService);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/flags/new-checkout/evaluate");
        request.addHeader("X-API-Key", "chave-invalida");

        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain filterChain = mock(FilterChain.class);

        when(applicationService.findByApiKey("chave-invalida"))
                .thenThrow(new IllegalArgumentException("API Key inválida."));

        apiKeyFilter.doFilter(request, response, filterChain);

        assertEquals(401, response.getStatus());
        verify(applicationService).findByApiKey("chave-invalida");
        verifyNoInteractions(filterChain);
    }

    @Test
    void shouldContinueFilterChainWhenApiKeyIsValid() throws Exception {
        ApplicationService applicationService = mock(ApplicationService.class);
        ApiKeyFilter apiKeyFilter = new ApiKeyFilter(applicationService);

        Application application = new Application();
        application.setId(1L);
        application.setName("Minha API");

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/flags/new-checkout/evaluate");
        request.addHeader("X-API-Key", "chave-valida");

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        when(applicationService.findByApiKey("chave-valida"))
                .thenReturn(application);

        doAnswer(invocation -> {
            assertEquals(application, ApplicationContext.get());
            return null;
        }).when(filterChain).doFilter(request, response);

        apiKeyFilter.doFilter(request, response, filterChain);

        verify(applicationService).findByApiKey("chave-valida");
        verify(filterChain).doFilter(request, response);

        assertEquals(200, response.getStatus());
        assertNull(ApplicationContext.get());
    }

    @Test
    void shouldSkipFilterForNonEvaluationEndpoints() throws Exception {
        ApplicationService applicationService = mock(ApplicationService.class);
        ApiKeyFilter apiKeyFilter = new ApiKeyFilter(applicationService);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/applications/1/flags");

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        apiKeyFilter.doFilter(request, response, filterChain);

        verifyNoInteractions(applicationService);
        verify(filterChain).doFilter(request, response);
        assertEquals(200, response.getStatus());
    }
}
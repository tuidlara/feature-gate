package com.arthur.switchboard.security;

import com.arthur.switchboard.entity.Application;
import com.arthur.switchboard.service.ApplicationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    private final ApplicationService applicationService;

    public ApiKeyFilter(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().endsWith("/evaluate");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String apiKey = request.getHeader("X-API-Key");

        if (apiKey == null || apiKey.isBlank()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // gera o hash da chave recebida e procura no banco a aplicação correspondente
        Application application;

        try {
            application = applicationService.findByApiKey(apiKey);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        ApplicationContext.set(application);

        try {
            filterChain.doFilter(request, response);
        } finally {
            ApplicationContext.clear();
        }

    }

}

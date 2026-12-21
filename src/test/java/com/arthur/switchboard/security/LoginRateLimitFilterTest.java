package com.arthur.switchboard.security;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class LoginRateLimitFilterTest {

    private LoginRateLimitFilter filter;

    @BeforeEach
    void setUp() {
        filter = new LoginRateLimitFilter();
    }

    @Test
    void devePermitirAsCincoPrimeirasTentativas() throws ServletException, IOException {

        for (int i = 0; i < 5; i++) {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.setMethod("POST");
            request.setServletPath("/api/auth/login");
            request.setRemoteAddr("192.168.0.10");

            MockHttpServletResponse response = new MockHttpServletResponse();

            filter.doFilter(request, response, (req, res) -> {
            });

            assertNotEquals(429, response.getStatus());
        }
    }

    @Test
    void deveBloquearASextaTentativa() throws ServletException, IOException {

        MockHttpServletResponse response = null;

        for (int i = 0; i < 6; i++) {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.setMethod("POST");
            request.setServletPath("/api/auth/login");
            request.setRemoteAddr("192.168.0.10");

            response = new MockHttpServletResponse();

            filter.doFilter(request, response, (req, res) -> {
            });
        }

        assertEquals(429, response.getStatus());
    }
}

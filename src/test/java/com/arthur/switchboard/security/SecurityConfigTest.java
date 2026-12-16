package com.arthur.switchboard.security;

import com.arthur.switchboard.entity.Admin;
import com.arthur.switchboard.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void shouldAllowAccessWhenTokenIsValid() throws Exception {
        Admin admin = new Admin();
        admin.setUsername("admin");

        String token = jwtService.gerarToken(admin);

        mockMvc.perform(get("/api/applications/1/flags")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn401WhenAccessingAdminEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/applications/1/flags"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn401WhenAccessingAdminEndpointWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/applications/1/flags")
                        .header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }
}
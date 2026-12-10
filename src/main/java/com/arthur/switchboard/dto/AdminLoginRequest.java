package com.arthur.switchboard.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminLoginRequest(
        @NotBlank(message = "Username é obrigatório.")
        String username,

        @NotBlank(message = "Senha é obrigatória.")
        String password
) {}

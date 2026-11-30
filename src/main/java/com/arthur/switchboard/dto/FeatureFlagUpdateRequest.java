package com.arthur.switchboard.dto;

import jakarta.validation.constraints.*;

public record FeatureFlagUpdateRequest(
        @NotBlank(message = "Nome não pode ser vazio.")
        @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres.")
        String name,

        @NotBlank(message = "Descrição não pode ser vazia.")
        @Size(max = 255, message = "Descrição deve ter no máximo 255 caracteres.")
        String description,

        @NotNull(message = "O status enabled é obrigatório.")
        Boolean enabled,

        @NotNull(message = "A porcentagem de rollout é obrigatória.")
        @Min(value = 0, message = "A porcentagem mínima é 0.")
        @Max(value = 100, message = "A porcentagem máxima é 100.")
        Integer rolloutPercentage
) {
}

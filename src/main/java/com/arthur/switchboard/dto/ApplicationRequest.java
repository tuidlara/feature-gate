package com.arthur.switchboard.dto;

import jakarta.validation.constraints.NotBlank;

public record ApplicationRequest(
        @NotBlank String name
) {
}
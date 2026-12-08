package com.arthur.switchboard.dto;

public record ApplicationResponse(
        Long id,
        String name,
        String apiKey
) {
}
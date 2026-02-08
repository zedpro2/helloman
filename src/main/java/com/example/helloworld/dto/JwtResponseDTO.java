
package com.example.helloworld.dto;

public record JwtResponseDTO(
        String accessToken,
        String type,
        String username,
        String role // O List<String> se gestisci ruoli multipli
) {}
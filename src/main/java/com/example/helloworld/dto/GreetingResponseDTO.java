package com.example.helloworld.dto;

public record GreetingResponseDTO(
        String content,
        String timestamp
) {}
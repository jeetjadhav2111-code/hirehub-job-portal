package com.hirehub.hirehub_backend.auth.dto;

public record LoginResponse(
    String accessToken,
    String tokenType,
    Long userId,
    String fullName,
    String email,
    String role
) {
}
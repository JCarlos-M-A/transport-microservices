package com.mobility.auth.auth;

import io.swagger.v3.oas.annotations.media.Schema;

public record TokenResponseDTO(
        @Schema(description = "Token JWT para autenticarse en el servicio de transporte") String token,
        @Schema(example = "Bearer") String tokenType,
        @Schema(example = "3600") long expiresInSeconds) {
}


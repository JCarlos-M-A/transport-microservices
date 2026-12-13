package com.mobility.transport.driver;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record DriverResponseDTO(
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID id,
        @Schema(example = "Ana López") String name,
        @Schema(example = "LIC-123") String licenseNumber,
        @Schema(example = "true") boolean active) {
}


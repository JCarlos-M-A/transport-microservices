package com.mobility.transport.order;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

public record OrderResponseDTO(
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID id,
        @Schema(example = "CREATED") OrderStatus status,
        @Schema(example = "México") String origin,
        @Schema(example = "Queretaro") String destination,
        @Schema(example = "2026-12-13T17:47:02.882Z") Instant createdAt,
        @Schema(example = "2026-12-13T17:47:02.882Z") Instant updatedAt) {
}


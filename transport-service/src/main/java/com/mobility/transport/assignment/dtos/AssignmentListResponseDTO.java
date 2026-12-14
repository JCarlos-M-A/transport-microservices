package com.mobility.transport.assignment.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record AssignmentListResponseDTO(
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID id,
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID orderId,
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID driverId,
        @Schema(example = "2026-12-13T17:47:02.882Z") Instant assignedAt,
        @Schema(example = "documento.pdf") String pdfFileName,
        @Schema(example = "foto.jpg") String imageFileName) {
}

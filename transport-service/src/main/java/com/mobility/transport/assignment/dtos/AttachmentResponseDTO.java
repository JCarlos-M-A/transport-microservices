package com.mobility.transport.assignment.dtos;

import com.mobility.transport.assignment.AttachmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

public record AttachmentResponseDTO(
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID id,
        @Schema(example = "PDF") AttachmentType type,
        @Schema(example = "documento.pdf") String originalName,
        @Schema(example = "application/pdf") String contentType,
        @Schema(example = "1024") long size,
        @Schema(example = "2026-12-13T17:47:02.882Z") Instant uploadedAt) {
}


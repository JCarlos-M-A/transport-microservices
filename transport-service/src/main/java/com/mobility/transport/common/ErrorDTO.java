package com.mobility.transport.common;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detalle estandarizado de un error de la API")
public record ErrorDTO(
        @Schema(example = "400") int status,
        @Schema(example = "BAD_REQUEST") String error,
        @Schema(example = "Los datos de la solicitud no son válidos") String message) {
}


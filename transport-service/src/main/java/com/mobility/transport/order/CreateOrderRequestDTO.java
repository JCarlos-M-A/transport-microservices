package com.mobility.transport.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrderRequestDTO(
        @NotBlank @Size(max = 255) String origin,
        @NotBlank @Size(max = 255) String destination) {
}


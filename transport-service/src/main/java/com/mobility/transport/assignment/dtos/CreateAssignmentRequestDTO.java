package com.mobility.transport.assignment.dtos;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateAssignmentRequestDTO(
        @NotNull UUID orderId,
        @NotNull UUID driverId) {
}

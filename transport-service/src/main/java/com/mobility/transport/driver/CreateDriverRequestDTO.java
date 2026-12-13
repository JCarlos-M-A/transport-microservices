package com.mobility.transport.driver;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDriverRequestDTO(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 50) String licenseNumber) {
}


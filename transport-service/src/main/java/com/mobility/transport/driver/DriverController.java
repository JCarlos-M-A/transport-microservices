package com.mobility.transport.driver;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
@Tag(name = "Conductores", description = "Registro y consulta de conductores activos")
public class DriverController {
    private final DriverService driverService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear conductor", description = "Registra un conductor activo con un número de licencia único.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Conductor creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o número de licencia duplicado"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o vencido")
    })
    public DriverResponseDTO create(@Valid @RequestBody CreateDriverRequestDTO request) {
        return driverService.create(request);
    }

    @GetMapping
    @Operation(summary = "Listar conductores activos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de conductores activos"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o vencido")
    })
    public List<DriverResponseDTO> listActive() {
        return driverService.listActive();
    }
}

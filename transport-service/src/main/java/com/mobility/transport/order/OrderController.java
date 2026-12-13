package com.mobility.transport.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Órdenes", description = "Creación, consulta y actualización del estado de órdenes de transporte")
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear orden")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Orden creada"),
            @ApiResponse(responseCode = "400", description = "Datos de origen o destino inválidos"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o vencido")
    })
    public OrderResponseDTO create(@Valid @RequestBody CreateOrderRequestDTO request) {
        return orderService.create(request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Actualizar estado de una orden", description = "Permite las transiciones CREATED → IN_TRANSIT → DELIVERED y la cancelación desde CREATED o IN_TRANSIT.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", description = "Transición de estado o datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o vencido"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    public OrderResponseDTO updateStatus(@PathVariable UUID id,
                                         @Valid @RequestBody UpdateOrderStatusRequestDTO request) {
        return orderService.updateStatus(id, request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar orden por identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orden encontrada"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o vencido"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")
    })
    public OrderResponseDTO find(@PathVariable UUID id) {
        return orderService.find(id);
    }

    @GetMapping
    @Operation(summary = "Listar órdenes", description = "Permite filtrar por estado, fecha, origen y destino.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de órdenes"),
            @ApiResponse(responseCode = "400", description = "El rango de fechas es inválido"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o vencido")
    })
    public List<OrderResponseDTO> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination) {
        return orderService.list(status, from, to, origin, destination);
    }
}


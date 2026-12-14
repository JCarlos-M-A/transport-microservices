package com.mobility.transport.assignment;

import com.mobility.transport.assignment.dtos.AssignmentListResponseDTO;
import com.mobility.transport.assignment.dtos.AssignmentResponseDTO;
import com.mobility.transport.assignment.dtos.AttachmentResponseDTO;
import com.mobility.transport.assignment.dtos.CreateAssignmentRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
@Tag(name = "Asignaciones", description = "Asignación de órdenes y carga de documentos del conductor")
public class AssignmentController {
    private final AssignmentService assignmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Asignar conductor a una orden", description = "Crea una asignación si la orden está en CREATED, el conductor está activo y no tiene otra orden activa.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Asignación creada"),
            @ApiResponse(responseCode = "400", description = "La asignación incumple una regla de negocio o los datos son inválidos"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o vencido"),
            @ApiResponse(responseCode = "404", description = "Orden o conductor no encontrado")
    })
    public AssignmentResponseDTO assign(@Valid @RequestBody CreateAssignmentRequestDTO request) {
        return assignmentService.assign(request.orderId(), request.driverId());
    }
    
    @GetMapping
    @Operation(summary = "Listar asignaciones", description = "Permite listar asignaciones.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de asignaciones"),
    })
    public List<AssignmentListResponseDTO> list() {
        return assignmentService.list();
    }
    
    @PostMapping(value = "/{orderId}/attachments/pdf",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar PDF a una asignación", description = "Agrega un único PDF de hasta 10 MB a la asignación de la orden.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "PDF agregado"),
            @ApiResponse(responseCode = "400", description = "Archivo PDF o regla de adjuntos inválida"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o vencido"),
            @ApiResponse(responseCode = "404", description = "No existe una asignación para la orden indicada")
    })
    public AttachmentResponseDTO attachPdf(
            @PathVariable UUID orderId,
            @RequestPart("file") MultipartFile file) {
        return assignmentService.attachPdf(orderId, file);
    }

    @PostMapping(value = "/{orderId}/attachments/image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar imagen a una asignación", description = "Agrega una única imagen PNG/JPG de hasta 10 MB a la asignación de la orden.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Imagen agregada"),
            @ApiResponse(responseCode = "400", description = "Archivo de imagen o regla de adjuntos inválida"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido o vencido"),
            @ApiResponse(responseCode = "404", description = "No existe una asignación para la orden indicada")
    })
    public AttachmentResponseDTO attachImage(
            @PathVariable UUID orderId,
            @RequestPart("file") MultipartFile file) {
        return assignmentService.attachImage(orderId, file);
    }
}


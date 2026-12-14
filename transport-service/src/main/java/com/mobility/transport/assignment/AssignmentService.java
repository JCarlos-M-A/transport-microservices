package com.mobility.transport.assignment;

import com.mobility.transport.assignment.dtos.AssignmentListResponseDTO;
import com.mobility.transport.assignment.dtos.AssignmentResponseDTO;
import com.mobility.transport.assignment.dtos.AttachmentResponseDTO;
import com.mobility.transport.common.InvalidRequestException;
import com.mobility.transport.common.ResourceNotFoundException;
import com.mobility.transport.driver.Driver;
import com.mobility.transport.driver.DriverRepository;
import com.mobility.transport.order.Order;
import com.mobility.transport.order.OrderRepository;
import com.mobility.transport.order.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {
    private static final List<OrderStatus> ACTIVE_ORDER_STATUSES = List.of(OrderStatus.CREATED, OrderStatus.IN_TRANSIT);
    private final AssignmentRepository assignmentRepository;
    private final AttachmentRepository attachmentRepository;
    private final OrderRepository orderRepository;
    private final DriverRepository driverRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public AssignmentResponseDTO assign(UUID orderId, UUID driverId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + orderId));
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Conductor no encontrado: " + driverId));
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new InvalidRequestException("La orden debe estar en estado CREATED");
        }
        if (!driver.isActive()) {
            throw new InvalidRequestException("El conductor no está activo");
        }
        if (assignmentRepository.existsByOrderId(orderId)) {
            throw new InvalidRequestException("La orden ya tiene una asignación");
        }
        if (assignmentRepository.existsByDriverIdAndOrderStatusIn(driverId, ACTIVE_ORDER_STATUSES)) {
            throw new InvalidRequestException("El conductor ya tiene una orden activa");
        }
        Assignment assignment = new Assignment();
        assignment.setOrder(order);
        assignment.setDriver(driver);
        return AssignmentMapper.toResponse(assignmentRepository.save(assignment));
    }

    @Transactional
    public AttachmentResponseDTO attachPdf(UUID orderId, MultipartFile file) {
        return attach(orderId, AttachmentType.PDF, file);
    }

    @Transactional
    public AttachmentResponseDTO attachImage(UUID orderId, MultipartFile file) {
        return attach(orderId, AttachmentType.IMAGE, file);
    }

    public List<AssignmentListResponseDTO> list() {
        return assignmentRepository.findAll()
                .stream()
                .map(assignment -> AssignmentMapper.toListResponse(
                        assignment,
                        attachmentFileName(assignment, AttachmentType.PDF),
                        attachmentFileName(assignment, AttachmentType.IMAGE)))
                .toList();
    }

    private String attachmentFileName(Assignment assignment, AttachmentType type) {
        return attachmentRepository.findByAssignmentIdAndType(assignment.getId(), type)
                .map(Attachment::getOriginalName)
                .orElse(null);
    }

    private AttachmentResponseDTO attach(UUID orderId, AttachmentType type, MultipartFile file) {
        Assignment assignment = assignmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una asignación para la orden: " + orderId));
        if (attachmentRepository.existsByAssignmentIdAndType(assignment.getId(), type)) {
            throw new InvalidRequestException("La asignación ya tiene un adjunto de tipo " + type);
        }
        StoredFile storedFile = fileStorageService.store(file, type);
        Attachment attachment = new Attachment();
        attachment.setAssignment(assignment);
        attachment.setType(type);
        attachment.setOriginalName(storedFile.originalName());
        attachment.setStorageName(storedFile.storageName());
        attachment.setContentType(storedFile.contentType());
        attachment.setSize(storedFile.size());
        return AssignmentMapper.toResponse(attachmentRepository.save(attachment));
    }
}

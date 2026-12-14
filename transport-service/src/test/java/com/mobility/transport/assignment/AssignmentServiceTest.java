package com.mobility.transport.assignment;

import com.mobility.transport.assignment.dtos.AssignmentListResponseDTO;
import com.mobility.transport.assignment.dtos.AssignmentResponseDTO;
import com.mobility.transport.common.InvalidRequestException;
import com.mobility.transport.driver.Driver;
import com.mobility.transport.driver.DriverRepository;
import com.mobility.transport.order.Order;
import com.mobility.transport.order.OrderRepository;
import com.mobility.transport.order.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {
    @Mock
    private AssignmentRepository assignmentRepository;
    @Mock
    private AttachmentRepository attachmentRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private DriverRepository driverRepository;
    @Mock
    private FileStorageService fileStorageService;
    @InjectMocks
    private AssignmentService assignmentService;

    @Test
    void assignsActiveDriverToCreatedOrder() {
        UUID orderId = UUID.randomUUID();
        UUID driverId = UUID.randomUUID();
        Order order = order(OrderStatus.CREATED);
        order.setId(orderId);
        Driver driver = driver(true);
        driver.setId(driverId);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(driverRepository.findById(driverId)).thenReturn(Optional.of(driver));
        when(assignmentRepository.existsByOrderId(orderId)).thenReturn(false);
        when(assignmentRepository.existsByDriverIdAndOrderStatusIn(
                org.mockito.ArgumentMatchers.eq(driverId), org.mockito.ArgumentMatchers.anyCollection())).thenReturn(false);
        when(assignmentRepository.save(any(Assignment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AssignmentResponseDTO response = assignmentService.assign(orderId, driverId);

        assertThat(response.orderId()).isEqualTo(orderId);
        assertThat(response.driverId()).isEqualTo(driverId);
    }

    @Test
    void rejectsInactiveDriver() {
        UUID orderId = UUID.randomUUID();
        UUID driverId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order(OrderStatus.CREATED)));
        when(driverRepository.findById(driverId)).thenReturn(Optional.of(driver(false)));

        assertThatThrownBy(() -> assignmentService.assign(orderId, driverId))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void rejectsDriverWithAnActiveOrder() {
        UUID orderId = UUID.randomUUID();
        UUID driverId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order(OrderStatus.CREATED)));
        when(driverRepository.findById(driverId)).thenReturn(Optional.of(driver(true)));
        when(assignmentRepository.existsByOrderId(orderId)).thenReturn(false);
        when(assignmentRepository.existsByDriverIdAndOrderStatusIn(
                org.mockito.ArgumentMatchers.eq(driverId), org.mockito.ArgumentMatchers.anyCollection())).thenReturn(true);

        assertThatThrownBy(() -> assignmentService.assign(orderId, driverId))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void attachesPdfWithPdfType() {
        UUID orderId = UUID.randomUUID();
        MultipartFile file = mock(MultipartFile.class);
        Assignment assignment = assignment();
        when(assignmentRepository.findByOrderId(orderId)).thenReturn(Optional.of(assignment));
        when(attachmentRepository.existsByAssignmentIdAndType(assignment.getId(), AttachmentType.PDF))
                .thenReturn(false);
        when(fileStorageService.store(file, AttachmentType.PDF))
                .thenReturn(new StoredFile("stored.pdf", "document.pdf", "application/pdf", 1024));
        when(attachmentRepository.save(any(Attachment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assignmentService.attachPdf(orderId, file);

        verify(fileStorageService).store(file, AttachmentType.PDF);
    }

    @Test
    void attachesImageWithImageType() {
        UUID orderId = UUID.randomUUID();
        MultipartFile file = mock(MultipartFile.class);
        Assignment assignment = assignment();
        when(assignmentRepository.findByOrderId(orderId)).thenReturn(Optional.of(assignment));
        when(attachmentRepository.existsByAssignmentIdAndType(assignment.getId(), AttachmentType.IMAGE))
                .thenReturn(false);
        when(fileStorageService.store(file, AttachmentType.IMAGE))
                .thenReturn(new StoredFile("stored.png", "image.png", "image/png", 1024));
        when(attachmentRepository.save(any(Attachment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assignmentService.attachImage(orderId, file);

        verify(fileStorageService).store(eq(file), eq(AttachmentType.IMAGE));
    }

    @Test
    void listsAssignmentsWithAttachmentFileNames() {
        UUID assignmentId = UUID.randomUUID();
        Assignment assignment = assignment();
        assignment.setId(assignmentId);
        assignment.setOrder(order(OrderStatus.CREATED));
        assignment.setDriver(driver(true));
        Attachment pdf = attachment(AttachmentType.PDF, "documento.pdf");
        Attachment image = attachment(AttachmentType.IMAGE, "foto.jpg");
        when(assignmentRepository.findAll()).thenReturn(List.of(assignment));
        when(attachmentRepository.findByAssignmentIdAndType(assignmentId, AttachmentType.PDF))
                .thenReturn(Optional.of(pdf));
        when(attachmentRepository.findByAssignmentIdAndType(assignmentId, AttachmentType.IMAGE))
                .thenReturn(Optional.of(image));

        AssignmentListResponseDTO response = assignmentService.list().get(0);

        assertThat(response.pdfFileName()).isEqualTo("documento.pdf");
        assertThat(response.imageFileName()).isEqualTo("foto.jpg");
    }

    private Order order(OrderStatus status) {
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setStatus(status);
        order.setOrigin("Bogota");
        order.setDestination("Medellin");
        return order;
    }

    private Driver driver(boolean active) {
        Driver driver = new Driver();
        driver.setId(UUID.randomUUID());
        driver.setName("Ana");
        driver.setLicenseNumber("LIC-123");
        driver.setActive(active);
        return driver;
    }

    private Assignment assignment() {
        Assignment assignment = new Assignment();
        assignment.setId(UUID.randomUUID());
        return assignment;
    }

    private Attachment attachment(AttachmentType type, String originalName) {
        Attachment attachment = new Attachment();
        attachment.setType(type);
        attachment.setOriginalName(originalName);
        return attachment;
    }
}


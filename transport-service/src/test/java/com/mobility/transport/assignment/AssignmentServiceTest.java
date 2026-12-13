package com.mobility.transport.assignment;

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

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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
}


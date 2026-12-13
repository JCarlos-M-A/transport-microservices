package com.mobility.transport.order;

import com.mobility.transport.common.InvalidRequestException;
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
class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;
    @InjectMocks
    private OrderService orderService;

    @Test
    void updatesCreatedOrderToInTransit() {
        UUID id = UUID.randomUUID();
        Order order = order(OrderStatus.CREATED);
        when(orderRepository.findById(id)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponseDTO response = orderService.updateStatus(
                id, new UpdateOrderStatusRequestDTO(OrderStatus.IN_TRANSIT));

        assertThat(response.status()).isEqualTo(OrderStatus.IN_TRANSIT);
    }

    @Test
    void rejectsInvalidStatusTransition() {
        UUID id = UUID.randomUUID();
        Order order = order(OrderStatus.DELIVERED);
        when(orderRepository.findById(id)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus(
                id, new UpdateOrderStatusRequestDTO(OrderStatus.IN_TRANSIT)))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void allowsOnlyDefinedTransitions() {
        assertThat(OrderService.isValidTransition(OrderStatus.CREATED, OrderStatus.IN_TRANSIT)).isTrue();
        assertThat(OrderService.isValidTransition(OrderStatus.IN_TRANSIT, OrderStatus.DELIVERED)).isTrue();
        assertThat(OrderService.isValidTransition(OrderStatus.CREATED, OrderStatus.DELIVERED)).isFalse();
        assertThat(OrderService.isValidTransition(OrderStatus.CANCELLED, OrderStatus.CREATED)).isFalse();
    }

    private Order order(OrderStatus status) {
        Order order = new Order();
        order.setStatus(status);
        order.setOrigin("Bogota");
        order.setDestination("Medellin");
        return order;
    }
}


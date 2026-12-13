package com.mobility.transport.order;

import com.mobility.transport.common.InvalidRequestException;
import com.mobility.transport.common.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponseDTO create(CreateOrderRequestDTO request) {
        Order order = new Order();
        order.setOrigin(request.origin().trim());
        order.setDestination(request.destination().trim());
        order.setStatus(OrderStatus.CREATED);
        return OrderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponseDTO updateStatus(UUID id, UpdateOrderStatusRequestDTO request) {
        Order order = findById(id);
        if (!isValidTransition(order.getStatus(), request.status())) {
            throw new InvalidRequestException("Transición de estado no válida de " + order.getStatus()
                    + " a " + request.status());
        }
        order.setStatus(request.status());
        return OrderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO find(UUID id) {
        return OrderMapper.toResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> list(OrderStatus status, Instant from, Instant to, String origin, String destination) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidRequestException("La fecha inicial debe ser anterior a la fecha final");
        }
        Specification<Order> specification = OrderSpecifications.withFilters(status, from, to, origin, destination);
        return orderRepository.findAll(specification).stream().map(OrderMapper::toResponse).toList();
    }

    private Order findById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + id));
    }

    static boolean isValidTransition(OrderStatus current, OrderStatus target) {
        if (current == target) {
            return false;
        }
        return switch (current) {
            case CREATED -> target == OrderStatus.IN_TRANSIT || target == OrderStatus.CANCELLED;
            case IN_TRANSIT -> target == OrderStatus.DELIVERED || target == OrderStatus.CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}


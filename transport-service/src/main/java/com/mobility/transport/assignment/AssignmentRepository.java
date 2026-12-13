package com.mobility.transport.assignment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.Collection;
import java.util.UUID;

import com.mobility.transport.order.OrderStatus;

public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {
    Optional<Assignment> findByOrderId(UUID orderId);
    boolean existsByOrderId(UUID orderId);
    boolean existsByDriverIdAndOrderStatusIn(UUID driverId, Collection<OrderStatus> statuses);
}


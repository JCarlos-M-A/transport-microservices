package com.mobility.transport.order;

public final class OrderMapper {
    private OrderMapper() {
    }

    public static OrderResponseDTO toResponse(Order order) {
        return new OrderResponseDTO( order.getId()
                                   , order.getStatus()
                                   , order.getOrigin()
                                   , order.getDestination()
                                   , order.getCreatedAt()
                                   , order.getUpdatedAt());
    }
}


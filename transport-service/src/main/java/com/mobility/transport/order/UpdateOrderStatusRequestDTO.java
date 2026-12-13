package com.mobility.transport.order;

import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequestDTO(@NotNull OrderStatus status) {
}


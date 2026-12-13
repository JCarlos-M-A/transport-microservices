package com.mobility.transport.order;

import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public final class OrderSpecifications {
    private OrderSpecifications() {
    }

    public static Specification<Order> withFilters(
            OrderStatus status, Instant from, Instant to, String origin, String destination) {
        Specification<Order> specification = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        if (status != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (from != null) {
            specification = specification.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), from));
        }
        if (to != null) {
            specification = specification.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), to));
        }
        if (origin != null && !origin.isBlank()) {
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("origin")), "%" + origin.toLowerCase() + "%"));
        }
        if (destination != null && !destination.isBlank()) {
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("destination")), "%" + destination.toLowerCase() + "%"));
        }
        return specification;
    }
}


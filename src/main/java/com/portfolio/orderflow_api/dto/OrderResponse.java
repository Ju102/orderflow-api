package com.portfolio.orderflow_api.dto;

import com.portfolio.orderflow_api.model.Order;
import com.portfolio.orderflow_api.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        Long customerId,
        String customerName,
        OrderStatus status,
        BigDecimal totalAmount,
        Instant createdAt,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(Order o) {
        List<OrderItemResponse> itemDtos = o.getItems().stream()
                .map(OrderItemResponse::from)
                .toList();
        return new OrderResponse(
                o.getId(),
                o.getCustomer().getId(),
                o.getCustomer().getName(),
                o.getStatus(),
                o.getTotalAmount(),
                o.getCreatedAt(),
                itemDtos
        );
    }
}
package com.portfolio.orderflow_api.dto;

import com.portfolio.orderflow_api.model.OrderItem;
import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId, String productSku, String productName, Integer quantity, BigDecimal unitPrice
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getProduct().getId(),
                item.getProduct().getSku(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice()
        );
    }
}

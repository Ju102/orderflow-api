package com.portfolio.orderflow_api.dto;

import com.portfolio.orderflow_api.model.Product;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id, String sku, String name, BigDecimal price, Integer stock, Instant createdAt
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getPrice(), p.getStock(), p.getCreatedAt());
    }
}
package com.portfolio.orderflow_api.dto;

import com.portfolio.orderflow_api.model.Customer;

import java.time.Instant;

public record CustomerResponse(Long id, String name, String email, Instant createdAt) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getEmail(), c.getCreatedAt());
    }
}

package com.portfolio.orderflow_api.model;

import com.portfolio.orderflow_api.exception.BusinessRuleException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Product() {}

    public Product(String sku, String name, BigDecimal price, Integer stock) {
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.createdAt = Instant.now();
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new BusinessRuleException("La cantidad debe ser mayor que 0");
        }
        if (this.stock < quantity) {
            throw new BusinessRuleException(
                    "Stock insuficiente para el producto " + this.sku +
                            " (disponible: " + this.stock + ", solicitado: " + quantity + ")"
            );
        }
        this.stock -= quantity;
    }

    public void increaseStock(int quantity) {
        this.stock += quantity;
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public Integer getStock() { return stock; }
    public Long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
}
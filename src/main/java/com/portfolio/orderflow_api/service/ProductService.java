package com.portfolio.orderflow_api.service;

import com.portfolio.orderflow_api.dto.CreateProductRequest;
import com.portfolio.orderflow_api.dto.ProductResponse;
import com.portfolio.orderflow_api.exception.BusinessRuleException;
import com.portfolio.orderflow_api.exception.ResourceNotFoundException;
import com.portfolio.orderflow_api.model.Product;
import com.portfolio.orderflow_api.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        if (productRepository.existsBySku(request.sku())) {
            throw new BusinessRuleException("Ya existe un producto con SKU: " + request.sku());
        }
        Product saved = productRepository.save(
                new Product(request.sku(), request.name(), request.price(), request.stock())
        );
        return ProductResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
        return ProductResponse.from(product);
    }
}

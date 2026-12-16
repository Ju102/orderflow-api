package com.portfolio.orderflow_api.service;

import com.portfolio.orderflow_api.dto.CreateOrderRequest;
import com.portfolio.orderflow_api.dto.OrderItemRequest;
import com.portfolio.orderflow_api.dto.OrderResponse;
import com.portfolio.orderflow_api.exception.BusinessRuleException;
import com.portfolio.orderflow_api.exception.ResourceNotFoundException;
import com.portfolio.orderflow_api.model.*;
import com.portfolio.orderflow_api.repository.CustomerRepository;
import com.portfolio.orderflow_api.repository.OrderRepository;
import com.portfolio.orderflow_api.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + request.customerId()));

        Order order = new Order(customer);
        for (OrderItemRequest itemReq : request.items()) {
            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + itemReq.productId()));
            order.addItem(product, itemReq.quantity());
        }

        Order saved = orderRepository.save(order);
        return OrderResponse.from(saved);
    }

    @Transactional
    public OrderResponse confirm(Long orderId) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado: " + orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessRuleException("Solo se pueden confirmar pedidos en estado PENDING");
        }

        for (OrderItem item : order.getItems()) {
            item.getProduct().decreaseStock(item.getQuantity());
        }

        order.setStatus(OrderStatus.CONFIRMED);
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse cancel(Long orderId) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado: " + orderId));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessRuleException("El pedido ya está cancelado");
        }

        if (order.getStatus() == OrderStatus.CONFIRMED) {
            for (OrderItem item : order.getItems()) {
                item.getProduct().increaseStock(item.getQuantity());
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long orderId) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado: " + orderId));
        return OrderResponse.from(order);
    }
}

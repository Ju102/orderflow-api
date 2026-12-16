package com.portfolio.orderflow_api.service;

import com.portfolio.orderflow_api.dto.CreateOrderRequest;
import com.portfolio.orderflow_api.dto.OrderItemRequest;
import com.portfolio.orderflow_api.dto.OrderResponse;
import com.portfolio.orderflow_api.exception.BusinessRuleException;
import com.portfolio.orderflow_api.model.*;
import com.portfolio.orderflow_api.repository.CustomerRepository;
import com.portfolio.orderflow_api.repository.OrderRepository;
import com.portfolio.orderflow_api.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private ProductRepository productRepository;

    @InjectMocks private OrderService orderService;

    private Customer customer;
    private Product laptop;

    @BeforeEach
    void setUp() {
        customer = new Customer("Ana Pérez", "ana@example.com");
        laptop = new Product("SKU-001", "Portátil", new BigDecimal("1000.00"), 5);
    }

    @Test
    void createOrder_calculatesTotalAndSetsPendingStatus() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(10L)).thenReturn(Optional.of(laptop));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateOrderRequest request = new CreateOrderRequest(1L, List.of(new OrderItemRequest(10L, 2)));
        OrderResponse response = orderService.create(request);

        assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(response.totalAmount()).isEqualByComparingTo("2000.00");
        assertThat(laptop.getStock()).isEqualTo(5); // Crear no descuenta stock todavía
    }

    @Test
    void confirmOrder_decreasesStockAndChangesStatusToConfirmed() {
        Order order = new Order(customer);
        order.addItem(laptop, 3);
        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.confirm(1L);

        assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(laptop.getStock()).isEqualTo(2);
    }

    @Test
    void confirmOrder_throwsExceptionWhenStockIsInsufficient() {
        Order order = new Order(customer);
        order.addItem(laptop, 10);
        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.confirm(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Stock insuficiente");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(laptop.getStock()).isEqualTo(5);
    }

    @Test
    void cancelConfirmedOrder_restoresStock() {
        Order order = new Order(customer);
        order.addItem(laptop, 3);
        laptop.decreaseStock(3); // Stock pasa a 2
        order.setStatus(OrderStatus.CONFIRMED);
        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.cancel(1L);

        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(laptop.getStock()).isEqualTo(5);
    }

    @Test
    void cancelPendingOrder_doesNotModifyStock() {
        Order order = new Order(customer);
        order.addItem(laptop, 3);
        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.cancel(1L);

        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(laptop.getStock()).isEqualTo(5);
    }

    @Test
    void cancelAlreadyCancelledOrder_throwsException() {
        Order order = new Order(customer);
        order.setStatus(OrderStatus.CANCELLED);
        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancel(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ya está cancelado");
    }
}

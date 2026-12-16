package com.portfolio.orderflow_api.service;

import com.portfolio.orderflow_api.dto.CreateCustomerRequest;
import com.portfolio.orderflow_api.dto.CustomerResponse;
import com.portfolio.orderflow_api.exception.BusinessRuleException;
import com.portfolio.orderflow_api.exception.ResourceNotFoundException;
import com.portfolio.orderflow_api.model.Customer;
import com.portfolio.orderflow_api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new BusinessRuleException("Ya existe un cliente con email: " + request.email());
        }
        Customer saved = customerRepository.save(new Customer(request.name(), request.email()));
        return CustomerResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        return customerRepository.findAll().stream().map(CustomerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + id));
        return CustomerResponse.from(customer);
    }
}

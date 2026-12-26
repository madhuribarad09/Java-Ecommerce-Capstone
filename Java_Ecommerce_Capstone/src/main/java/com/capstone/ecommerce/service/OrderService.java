package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.OrderRequest;
import com.capstone.ecommerce.entity.*;
import com.capstone.ecommerce.exception.BadRequestException;
import com.capstone.ecommerce.exception.ResourceNotFoundException;
import com.capstone.ecommerce.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {
    private final CustomerOrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderService(CustomerOrderRepository orderRepository, CustomerRepository customerRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository; this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }
    public List<CustomerOrder> findAll() { return orderRepository.findAll(); }
    public CustomerOrder findById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }
    public List<CustomerOrder> findByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId))
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }
    @Transactional
    public CustomerOrder place(OrderRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));
        CustomerOrder order = new CustomerOrder();
        order.setCustomer(customer);
        BigDecimal total = BigDecimal.ZERO;
        for (var line : request.items()) {
            Product product = productRepository.findById(line.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + line.productId()));
            if (product.getStock() < line.quantity())
                throw new BadRequestException("Insufficient stock for product: " + product.getName());
            product.setStock(product.getStock() - line.quantity());
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
            order.addItem(new OrderItem(product, line.quantity(), product.getPrice()));
        }
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }
    public CustomerOrder updateStatus(Long id, OrderStatus status) {
        CustomerOrder order = findById(id);
        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED)
            throw new BadRequestException("A delivered or cancelled order cannot be changed.");
        order.setStatus(status);
        return orderRepository.save(order);
    }
}

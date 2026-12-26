package com.capstone.ecommerce.controller;

import com.capstone.ecommerce.dto.*;
import com.capstone.ecommerce.entity.CustomerOrder;
import com.capstone.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }
    @GetMapping public List<CustomerOrder> all() { return service.findAll(); }
    @GetMapping("/{id}") public CustomerOrder one(@PathVariable Long id) { return service.findById(id); }
    @GetMapping("/customer/{customerId}") public List<CustomerOrder> byCustomer(@PathVariable Long customerId) {
        return service.findByCustomer(customerId);
    }
    @PostMapping public ResponseEntity<CustomerOrder> place(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.place(request));
    }
    @PatchMapping("/{id}/status") public CustomerOrder status(@PathVariable Long id,
            @Valid @RequestBody OrderStatusRequest request) {
        return service.updateStatus(id, request.status());
    }
}

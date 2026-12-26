package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.CustomerRequest;
import com.capstone.ecommerce.entity.Customer;
import com.capstone.ecommerce.exception.BadRequestException;
import com.capstone.ecommerce.exception.ResourceNotFoundException;
import com.capstone.ecommerce.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository repository;
    public CustomerService(CustomerRepository repository) { this.repository = repository; }
    public List<Customer> findAll() { return repository.findAll(); }
    public Customer findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }
    public Customer create(CustomerRequest request) {
        if (repository.existsByEmail(request.email())) throw new BadRequestException("Email is already registered.");
        return repository.save(new Customer(request.name(), request.email(), request.phone()));
    }
    public Customer update(Long id, CustomerRequest request) {
        Customer customer = findById(id);
        if (!customer.getEmail().equalsIgnoreCase(request.email()) && repository.existsByEmail(request.email()))
            throw new BadRequestException("Email is already registered.");
        customer.setName(request.name()); customer.setEmail(request.email()); customer.setPhone(request.phone());
        return repository.save(customer);
    }
    public void delete(Long id) { repository.delete(findById(id)); }
}

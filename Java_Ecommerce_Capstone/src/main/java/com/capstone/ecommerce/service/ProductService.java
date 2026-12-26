package com.capstone.ecommerce.service;

import com.capstone.ecommerce.dto.ProductRequest;
import com.capstone.ecommerce.entity.Product;
import com.capstone.ecommerce.exception.ResourceNotFoundException;
import com.capstone.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repository;
    public ProductService(ProductRepository repository) { this.repository = repository; }
    public List<Product> findAll() { return repository.findAll(); }
    public Product findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }
    public Product create(ProductRequest request) {
        return repository.save(new Product(request.name(), request.description(), request.price(), request.stock()));
    }
    public Product update(Long id, ProductRequest request) {
        Product product = findById(id);
        product.setName(request.name()); product.setDescription(request.description());
        product.setPrice(request.price()); product.setStock(request.stock());
        return repository.save(product);
    }
    public void delete(Long id) { repository.delete(findById(id)); }
}

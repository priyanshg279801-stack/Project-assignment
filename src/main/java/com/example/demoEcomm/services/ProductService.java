package com.example.demoEcomm.services;

import com.example.demoEcomm.entities.Product;
import com.example.demoEcomm.repositories.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository repository;

    @Cacheable(value = "products")
    public Product getById(Long id) {

        return repository.findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Product not found"));
    }

    @CacheEvict(value = "products", key = "#product.id")
    public Product update(Product product) {

        return repository.save(product);
    }
}

package com.shop.product_service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import org.springframework.kafka.core.KafkaTemplate;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final KafkaTemplate<String, String> kafka;

    public ProductService(ProductRepository repository,
                          KafkaTemplate<String, String> kafka) {
        this.repository = repository;
        this.kafka = kafka;
    }

    public List<Product> getAll() {
        return repository.findAll();
    }

    @Cacheable(value = "products", key = "#id")
    public Product getOne(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @CacheEvict(value = "search", allEntries = true)
    public Product add(Product product) {
        Product saved = repository.save(product);
        kafka.send("product-created", saved.getId().toString());
        return saved;
    }

    @Caching(evict = {
            @CacheEvict(value = "products", key = "#id"),
            @CacheEvict(value = "search", allEntries = true)
    })
    public Product update(Long id, Product input) {
        Product product = getOne(id);
        product.setName(input.getName());
        product.setPrice(input.getPrice());
        return repository.save(product);
    }

    @Caching(evict = {
            @CacheEvict(value = "products", key = "#id"),
            @CacheEvict(value = "search", allEntries = true)
    })
    public void delete(Long id) {
        repository.delete(getOne(id));
    }

    @Cacheable(value = "search", key = "#keyword")
    public List<Product> search(String keyword) {
        return repository.findTop20ByNameContaining(keyword);
    }
}
package com.shop.inventory_service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StockService {
    private final StockRepository repository;
    private final ProcessedOrderRepository processed;

    public StockService(StockRepository repository, ProcessedOrderRepository processed) {
        this.repository = repository;
        this.processed = processed;
    }

    public Stock get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Stock set(Long id, int quantity) {
        return repository.save(new Stock(id, quantity));
    }

    @Transactional
    public void reserve(Long id, int quantity) {
        if (repository.reserve(id, quantity) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not enough stock");
        }
    }

    @Transactional
    public boolean reserveForOrder(Long orderId, Long productId, int quantity) {
        var old = processed.findById(orderId);
        if (old.isPresent()) return old.get().isSuccess();

        boolean ok = repository.reserve(productId, quantity) == 1;
        processed.save(new ProcessedOrder(orderId, ok));
        return ok;
    }

    public void create(Long id) {
        if (!repository.existsById(id)) {
            repository.save(new Stock(id, 0));
        }
    }
}
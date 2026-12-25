package com.shop.inventory_service;

import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class StockController {
    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Stock get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public Stock set(@PathVariable Long id, @RequestParam @PositiveOrZero int quantity) {
        return service.set(id, quantity);
    }

    @PostMapping("/{id}/reserve")
    public void reserve(@PathVariable Long id, @RequestParam @Positive int quantity) {
        service.reserve(id, quantity);
    }
}

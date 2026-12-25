package com.shop.order_service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;



@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public record OrderRequest(@NotNull Long productId, @Positive int quantity) {}

    private final OrderRepository repository;

    public OrderController(OrderRepository repository, OrderService service) {
        this.repository = repository;
        this.service = service;
    }

    @PostMapping
    public Order create(@AuthenticationPrincipal Jwt user,
                        @Valid @RequestBody OrderRequest request) {
        return service.create(user.getSubject(), request.productId(), request.quantity());
    }

    @GetMapping("/{id}")
    public Order getOne(@AuthenticationPrincipal Jwt user, @PathVariable Long id) {
        return repository.findById(id)
                .filter(o -> user.getSubject().equals(o.getUsername()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}

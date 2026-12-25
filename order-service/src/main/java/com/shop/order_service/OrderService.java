package com.shop.order_service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
public class OrderService {
    record OrderCreated(Long orderId, Long productId, int quantity) {}
    record StockResult(Long orderId, boolean success) {}
    record OrderConfirmed(String username, Long productId) {}

    private final OrderRepository repository;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public OrderService(OrderRepository repository,
                        KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.repository = repository;
        this.kafka = kafka;
        this.json = json;
    }

    public Order create(String username, Long productId, int quantity) {
        Order order = repository.save(new Order(username, productId, quantity));
        var event = new OrderCreated(order.getId(), productId, quantity);
        kafka.send("order-created", json.writeValueAsString(event));
        return order;
    }

    @KafkaListener(topics = "stock-result")
    public void onStockResult(String message) {
        var result = json.readValue(message, StockResult.class);
        Order order = repository.findById(result.orderId()).orElseThrow();
        order.setStatus(result.success() ? "CONFIRMED" : "CANCELLED");
        repository.save(order);
        if (result.success()) {
            var event = new OrderConfirmed(order.getUsername(), order.getProductId());
            kafka.send("order-confirmed", json.writeValueAsString(event));
        }
    }
}
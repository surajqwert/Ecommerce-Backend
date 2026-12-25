package com.shop.inventory_service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class StockListener {
    record OrderCreated(Long orderId, Long productId, int quantity) {}
    record StockResult(Long orderId, boolean success) {}

    private final StockService service;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public StockListener(StockService service,
                         KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.service = service;
        this.kafka = kafka;
        this.json = json;
    }

    @KafkaListener(topics = "order-created")
    public void onOrder(String message) {
        var order = json.readValue(message, OrderCreated.class);
        boolean ok = service.reserveForOrder(order.orderId(), order.productId(), order.quantity());
        var result = new StockResult(order.orderId(), ok);
        kafka.send("stock-result", json.writeValueAsString(result));
    }

    @KafkaListener(topics = "product-created")
    public void onProduct(String id) {
        service.create(Long.valueOf(id));
    }
}

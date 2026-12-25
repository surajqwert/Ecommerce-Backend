package com.shop.cart_service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class CartListener {
    record OrderConfirmed(String username, Long productId) {}

    private final StringRedisTemplate redis;
    private final JsonMapper json;

    public CartListener(StringRedisTemplate redis, JsonMapper json) {
        this.redis = redis;
        this.json = json;
    }

    @KafkaListener(topics = "order-confirmed")
    public void onConfirmed(String message) {
        var event = json.readValue(message, OrderConfirmed.class);
        redis.opsForHash().delete("cart:" + event.username(),
                event.productId().toString());
    }
}

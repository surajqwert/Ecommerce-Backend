package com.shop.cart_service;

import jakarta.validation.constraints.Positive;
import java.util.Map;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {
    private final StringRedisTemplate redis;

    public CartController(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @GetMapping
    public Map<Object, Object> view(@AuthenticationPrincipal Jwt user) {
        return redis.opsForHash().entries("cart:" + user.getSubject());
    }

    @PutMapping("/{productId}")
    public void set(@AuthenticationPrincipal Jwt user, @PathVariable Long productId,
                    @RequestParam @Positive int quantity) {
        redis.opsForHash().put("cart:" + user.getSubject(),
                productId.toString(), String.valueOf(quantity));
    }

    @DeleteMapping("/{productId}")
    public void remove(@AuthenticationPrincipal Jwt user, @PathVariable Long productId) {
        redis.opsForHash().delete("cart:" + user.getSubject(), productId.toString());
    }
}
package com.shop.order_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/order_test",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.kafka.listener.auto-startup=false"
})
class OrderFlowTest {

    @Autowired OrderController controller;
    @Autowired OrderService service;
    @MockitoBean KafkaTemplate<String, String> kafka;

    private Jwt user(String name) {
        return Jwt.withTokenValue("test").header("alg", "HS256").subject(name).build();
    }

    private Order placeOrder() {
        return controller.create(user("morya"), new OrderController.OrderRequest(1L, 2));
    }

    @Test
    void newOrderIsPendingAndPublished() {
        Order order = placeOrder();
        assertEquals("PENDING", order.getStatus());
        verify(kafka).send(eq("order-created"), contains("\"productId\":1"));
    }

    @Test
    void successConfirmsOrder() {
        Long id = placeOrder().getId();
        service.onStockResult("{\"orderId\":" + id + ",\"success\":true}");
        assertEquals("CONFIRMED", controller.getOne(user("morya"), id).getStatus());
        verify(kafka).send(eq("order-confirmed"), contains("morya"));
    }

    @Test
    void failureCancelsOrder() {
        Long id = placeOrder().getId();
        service.onStockResult("{\"orderId\":" + id + ",\"success\":false}");
        assertEquals("CANCELLED", controller.getOne(user("morya"), id).getStatus());
        verify(kafka, never()).send(eq("order-confirmed"), anyString());
    }

    @Test
    void cannotSeeAnotherUsersOrder() {
        Long id = placeOrder().getId();
        assertThrows(ResponseStatusException.class,
                () -> controller.getOne(user("rahul"), id));
    }
}
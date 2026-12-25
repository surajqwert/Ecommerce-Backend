package com.shop.inventory_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/inventory_test",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.kafka.listener.auto-startup=false"
})
class StockApiTest {

    @Autowired StockController controller;
    @Autowired StockListener listener;
    @MockitoBean KafkaTemplate<String, String> kafka;

    @Test
    void setsReadsAndReservesStock() {
        controller.set(10L, 5);
        controller.reserve(10L, 2);
        assertEquals(10L, controller.get(10L).getProductId());
        assertEquals(3, controller.get(10L).getQuantity());
    }

    @Test
    void failsForTooMuchOrUnknownProduct() {
        controller.set(11L, 1);
        assertThrows(ResponseStatusException.class, () -> controller.reserve(11L, 5));
        assertThrows(ResponseStatusException.class, () -> controller.get(999L));
    }

    @Test
    void handlesOrderMessage() {
        controller.set(12L, 5);
        listener.onOrder("{\"orderId\":400,\"productId\":12,\"quantity\":2}");
        assertEquals(3, controller.get(12L).getQuantity());
        verify(kafka).send(eq("stock-result"), contains("true"));
    }

    @Test
    void newProductStartsWithZeroStock() {
        listener.onProduct("13");
        assertEquals(0, controller.get(13L).getQuantity());

        controller.set(13L, 4);
        listener.onProduct("13");
        assertEquals(4, controller.get(13L).getQuantity());
    }
}
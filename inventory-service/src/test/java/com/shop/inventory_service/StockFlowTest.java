package com.shop.inventory_service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/inventory_test",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.kafka.listener.auto-startup=false"
})
class StockFlowTest {

    @Autowired StockService service;
    @MockitoBean KafkaTemplate<String, String> kafka;

    @Test
    void reservesStockWhenAvailable() {
        service.set(1L, 5);
        assertTrue(service.reserveForOrder(100L, 1L, 3));
        assertEquals(2, service.get(1L).getQuantity());
    }

    @Test
    void rejectsWhenNotEnoughStock() {
        service.set(2L, 1);
        assertFalse(service.reserveForOrder(200L, 2L, 3));
        assertEquals(1, service.get(2L).getQuantity());
    }

    @Test
    void duplicateOrderReducesStockOnlyOnce() {
        service.set(3L, 5);
        service.reserveForOrder(300L, 3L, 2);
        service.reserveForOrder(300L, 3L, 2);
        assertEquals(3, service.get(3L).getQuantity());
    }
}
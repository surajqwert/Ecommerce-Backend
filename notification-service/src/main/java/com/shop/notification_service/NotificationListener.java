package com.shop.notification_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {
    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    @KafkaListener(topics = "user-registered")
    public void welcome(String username) {
        log.info("Welcome email for {}", username);
    }

    @KafkaListener(topics = "order-confirmed")
    public void orderConfirmed(String message) {
        log.info("Order confirmation email: {}", message);
    }
}

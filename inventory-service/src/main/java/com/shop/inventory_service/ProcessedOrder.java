package com.shop.inventory_service;

import jakarta.persistence.*;

@Entity
public class ProcessedOrder {
    @Id
    private Long orderId;
    private boolean success;

    public ProcessedOrder() {}
    public ProcessedOrder(Long orderId, boolean success) {
        this.orderId = orderId;
        this.success = success;
    }
    public boolean isSuccess() { return success; }
}
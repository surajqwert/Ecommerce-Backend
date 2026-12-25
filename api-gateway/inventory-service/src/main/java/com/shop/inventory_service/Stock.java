package com.shop.inventory_service;

import jakarta.persistence.*;

@Entity
public class Stock {
    @Id
    private Long productId;
    private int quantity;

    public Stock() {}
    public Stock(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
}
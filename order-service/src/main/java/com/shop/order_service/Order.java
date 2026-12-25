package com.shop.order_service;

import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    private int quantity;
    private String status;

    public Order() {}
    public Order(String username, Long productId, int quantity) {
        this.username = username;
        this.productId = productId;
        this.quantity = quantity;
        this.status = "PENDING";
    }
    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    private String username;
    public String getUsername() { return username; }
}
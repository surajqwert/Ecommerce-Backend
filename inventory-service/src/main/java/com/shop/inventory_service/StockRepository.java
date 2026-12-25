package com.shop.inventory_service;

import org.springframework.data.jpa.repository.*;

public interface StockRepository extends JpaRepository<Stock, Long> {
    @Modifying
    @Query("update Stock s set s.quantity = s.quantity - :qty " +
            "where s.productId = :id and s.quantity >= :qty")
    int reserve(Long id, int qty);
}
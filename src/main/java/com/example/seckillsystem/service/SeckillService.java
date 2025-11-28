package com.example.seckillsystem.service;

import com.example.seckillsystem.entity.Product;
import java.util.List;

public interface SeckillService {
    List<Product> getActiveProducts();
    boolean seckillProduct(Long userId, Long productId);
    void preheatProducts();
}
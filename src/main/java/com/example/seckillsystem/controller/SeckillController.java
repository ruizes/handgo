package com.example.seckillsystem.controller;

import com.example.seckillsystem.entity.Product;
import com.example.seckillsystem.service.SeckillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/seckill")
public class SeckillController {
    @Autowired
    private SeckillService seckillService;
    
    @GetMapping("/products")
    public List<Product> getActiveProducts() {
        return seckillService.getActiveProducts();
    }
    
    @PostMapping("/{productId}")
    public boolean seckillProduct(@RequestParam Long userId, @PathVariable Long productId) {
        return seckillService.seckillProduct(userId, productId);
    }
    
    @PostMapping("/preheat")
    public void preheatProducts() {
        seckillService.preheatProducts();
    }
}
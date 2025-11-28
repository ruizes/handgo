package com.example.seckillsystem.service.impl;

import com.example.seckillsystem.entity.Order;
import com.example.seckillsystem.entity.Product;
import com.example.seckillsystem.repository.OrderRepository;
import com.example.seckillsystem.repository.ProductRepository;
import com.example.seckillsystem.service.SeckillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class SeckillServiceImpl implements SeckillService {
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String PRODUCT_STOCK_KEY = "seckill:product:stock:";
    private static final String USER_ORDER_KEY = "seckill:user:order:";
    
    @Override
    public List<Product> getActiveProducts() {
        // 从Redis中获取活跃商品，如果不存在则从数据库中获取
        String key = "seckill:active:products";
        List<Product> products = (List<Product>) redisTemplate.opsForValue().get(key);
        if (products == null) {
            // 这里应该从数据库中获取活跃商品，暂时返回空列表
            products = productRepository.findAll();
            redisTemplate.opsForValue().set(key, products, 5, TimeUnit.MINUTES);
        }
        return products;
    }
    
    @Override
    @Transactional
    public boolean seckillProduct(Long userId, Long productId) {
        // 1. 检查用户是否已经购买过该商品
        String userOrderKey = USER_ORDER_KEY + userId + ":" + productId;
        Boolean hasOrdered = redisTemplate.hasKey(userOrderKey);
        if (hasOrdered != null && hasOrdered) {
            return false;
        }
        
        // 2. 检查商品库存
        String stockKey = PRODUCT_STOCK_KEY + productId;
        Integer stock = (Integer) redisTemplate.opsForValue().get(stockKey);
        if (stock == null || stock <= 0) {
            return false;
        }
        
        // 3. 扣减库存
        Long result = redisTemplate.opsForValue().decrement(stockKey);
        if (result < 0) {
            return false;
        }
        
        // 4. 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setPrice(((Product) redisTemplate.opsForValue().get("seckill:product:" + productId)).getSeckillPrice());
        order.setQuantity(1);
        order.setCreateTime(LocalDateTime.now());
        orderRepository.save(order);
        
        // 5. 记录用户已购买
        redisTemplate.opsForValue().set(userOrderKey, "1", 24, TimeUnit.HOURS);
        
        return true;
    }
    
    @Override
    public void preheatProducts() {
        // 从数据库中获取所有商品并预热到Redis中
        List<Product> products = productRepository.findAll();
        for (Product product : products) {
            String productKey = "seckill:product:" + product.getId();
            redisTemplate.opsForValue().set(productKey, product);
            
            String stockKey = PRODUCT_STOCK_KEY + product.getId();
            redisTemplate.opsForValue().set(stockKey, product.getStock());
        }
    }
}
package com.atguigu.rocketmq.service;

import com.atguigu.rocketmq.dto.SeckillRequestDTO;
import com.atguigu.rocketmq.entity.SeckillOrder;
import com.atguigu.rocketmq.entity.SeckillProduct;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class SeckillService {
    private static final Logger log = LoggerFactory.getLogger(SeckillService.class);
    private static final String SECKILL_STOCK_PREFIX = "seckill:stock:";
    private static final String SECKILL_USER_PREFIX = "seckill:user:";
    private static final String SECKILL_TOPIC = "seckill_topic";
    
    @Autowired
    private RocketMQProducerService rocketMQProducer;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取秒杀商品列表
     */
    public List<SeckillProduct> getSeckillProducts() {
        // 模拟从数据库获取秒杀商品列表
        List<SeckillProduct> products = new ArrayList<>();
        
        SeckillProduct product1 = new SeckillProduct();
        product1.setSeckillId(1L);
        product1.setProductId(1L);
        product1.setProductName("智能手机");
        product1.setSeckillPrice(new BigDecimal("1999.00"));
        product1.setOriginalPrice(new BigDecimal("2999.00"));
        product1.setSeckillStock(10);
        product1.setLimitPerUser(1);
        product1.setSoldCount(0);
        products.add(product1);
        
        SeckillProduct product2 = new SeckillProduct();
        product2.setSeckillId(2L);
        product2.setProductId(2L);
        product2.setProductName("笔记本电脑");
        product2.setSeckillPrice(new BigDecimal("4999.00"));
        product2.setOriginalPrice(new BigDecimal("5999.00"));
        product2.setSeckillStock(5);
        product2.setLimitPerUser(1);
        product2.setSoldCount(0);
        products.add(product2);
        
        SeckillProduct product3 = new SeckillProduct();
        product3.setSeckillId(3L);
        product3.setProductId(3L);
        product3.setProductName("无线耳机");
        product3.setSeckillPrice(new BigDecimal("399.00"));
        product3.setOriginalPrice(new BigDecimal("799.00"));
        product3.setSeckillStock(20);
        product3.setLimitPerUser(2);
        product3.setSoldCount(0);
        products.add(product3);
        
        return products;
    }

    /**
     * 初始化Redis中的秒杀库存
     */
    public void initSeckillStock() {
        List<SeckillProduct> products = getSeckillProducts();
        for (SeckillProduct product : products) {
            String stockKey = SECKILL_STOCK_PREFIX + product.getSeckillId();
            redisTemplate.opsForValue().set(stockKey, product.getSeckillStock());
            log.info("初始化秒杀商品库存: seckillId={}, stock={}", 
                product.getSeckillId(), product.getSeckillStock());
        }
    }

    /**
     * 秒杀接口 - 高并发处理
     */
    public String seckill(SeckillRequestDTO request) {
        Long seckillId = request.getSeckillId();
        Long userId = request.getUserId();
        Integer quantity = request.getQuantity();
        
        // 1. 参数校验
        if (seckillId == null || userId == null || quantity == null || quantity <= 0) {
            return "参数错误";
        }
        
        // 2. 检查用户是否已经参与过该商品的秒杀
        String userKey = SECKILL_USER_PREFIX + seckillId + ":" + userId;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(userKey))) {
            return "您已经参与过该商品的秒杀";
        }
        
        // 3. Redis预减库存
        String stockKey = SECKILL_STOCK_PREFIX + seckillId;
        Long remainStock = redisTemplate.opsForValue().decrement(stockKey, quantity);
        
        if (remainStock < 0) {
            // 库存不足，恢复库存
            redisTemplate.opsForValue().increment(stockKey, quantity);
            return "库存不足";
        }
        
        // 4. 设置用户参与标记，防止重复秒杀
        redisTemplate.opsForValue().set(userKey, "1", 300, TimeUnit.SECONDS);
         
        try {
            // 5. 发送秒杀消息到RocketMQ进行异步处理
            String message = objectMapper.writeValueAsString(request);
            rocketMQProducer.sendMessage(SECKILL_TOPIC, "seckill", 
                "seckill-" + userId + "-" + System.currentTimeMillis(), message);
            
            log.info("秒杀请求已提交: userId={}, seckillId={}, quantity={}", 
                userId, seckillId, quantity);
            
            return "秒杀请求已提交，请稍后查看订单状态";
            
        } catch (Exception e) {
            log.error("发送秒杀消息失败", e);
            // 恢复库存和用户标记
            redisTemplate.opsForValue().increment(stockKey, quantity);
            redisTemplate.delete(userKey);
            return "系统繁忙，请稍后重试";
        }
    }

    /**
     * 处理秒杀消息 - 异步创建订单
     */
    public void processSeckillOrder(SeckillRequestDTO request) {
        try {
            // 模拟创建秒杀订单
            SeckillOrder order = createSeckillOrder(request);
            
            if (order != null) {
                log.info("秒杀订单创建成功: orderId={}, userId={}, seckillId={}", 
                    order.getSeckillOrderId(), order.getUserId(), order.getSeckillId());
            }
            
        } catch (Exception e) {
            log.error("处理秒杀订单失败: {}", request, e);
            // 这里可以加入重试逻辑或者死信队列处理
        }
    }

    /**
     * 创建秒杀订单
     */
    private SeckillOrder createSeckillOrder(SeckillRequestDTO request) {
        // 模拟从数据库获取秒杀商品信息
        SeckillProduct seckillProduct = getSeckillProductById(request.getSeckillId());
        if (seckillProduct == null) {
            log.error("秒杀商品不存在: seckillId={}", request.getSeckillId());
            return null;
        }
        
        // 创建秒杀订单
        SeckillOrder order = new SeckillOrder();
        order.setSeckillOrderId(System.currentTimeMillis()); // 模拟订单ID
        order.setUserId(request.getUserId());
        order.setSeckillId(request.getSeckillId());
        order.setProductId(seckillProduct.getProductId());
        order.setQuantity(request.getQuantity());
        order.setSeckillPrice(seckillProduct.getSeckillPrice());
        order.setTotalAmount(seckillProduct.getSeckillPrice().multiply(new BigDecimal(request.getQuantity())));
        order.setStatus(0); // 待付款
        order.setCreateTime(LocalDateTime.now());
        order.setProductName(seckillProduct.getProductName());
        order.setUsername("用户" + request.getUserId());
        
        // 这里应该保存到数据库
        log.info("模拟保存秒杀订单到数据库: {}", order);
        
        return order;
    }

    /**
     * 根据ID获取秒杀商品
     */
    private SeckillProduct getSeckillProductById(Long seckillId) {
        List<SeckillProduct> products = getSeckillProducts();
        return products.stream()
            .filter(p -> p.getSeckillId().equals(seckillId))
            .findFirst()
            .orElse(null);
    }

    /**
     * 获取当前库存
     */
    public Integer getCurrentStock(Long seckillId) {
        String stockKey = SECKILL_STOCK_PREFIX + seckillId;
        Object stock = redisTemplate.opsForValue().get(stockKey);
        return stock != null ? (Integer) stock : 0;
    }
}
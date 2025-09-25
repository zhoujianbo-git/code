package com.atguigu.rocketmq.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SeckillOrder {
    private Long seckillOrderId;
    private Long userId;
    private Long seckillId;
    private Long productId;
    private Integer quantity;
    private BigDecimal seckillPrice;
    private BigDecimal totalAmount;
    private Integer status; // 0-待付款 1-已付款 2-已取消
    private LocalDateTime createTime;
    
    // 关联信息
    private String username;
    private String productName;
}
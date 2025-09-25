package com.atguigu.rocketmq.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SeckillProduct {
    private Long seckillId;
    private Long activityId;
    private Long productId;
    private BigDecimal seckillPrice;
    private Integer seckillStock;
    private Integer limitPerUser;
    private Integer soldCount;
    private Integer version; // 乐观锁版本号
    
    // 关联的商品信息
    private String productName;
    private BigDecimal originalPrice;
}
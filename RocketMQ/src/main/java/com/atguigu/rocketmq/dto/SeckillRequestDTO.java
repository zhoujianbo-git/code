package com.atguigu.rocketmq.dto;

import lombok.Data;

@Data
public class SeckillRequestDTO {
    private Long userId;
    private Long seckillId;
    private Integer quantity;
    
    public SeckillRequestDTO() {}
    
    public SeckillRequestDTO(Long userId, Long seckillId, Integer quantity) {
        this.userId = userId;
        this.seckillId = seckillId;
        this.quantity = quantity;
    }
}
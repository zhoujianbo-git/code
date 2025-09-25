package com.itzhou.express_delivery.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付回调DTO
 * @author 32584
 */
@Data
public class PaymentCallbackDTO {
    
    /**
     * 第三方交易ID
     */
    private String transactionId;
    
    /**
     * 支付金额
     */
    private BigDecimal amount;
    
    /**
     * 支付状态
     */
    private String status;
    
    /**
     * 支付时间
     */
    private LocalDateTime paidAt;
    
    /**
     * 回调签名
     */
    private String signature;
    
    /**
     * 回调原始数据
     */
    private String rawData;
}
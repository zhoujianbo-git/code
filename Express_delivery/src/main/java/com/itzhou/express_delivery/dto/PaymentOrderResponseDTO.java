package com.itzhou.express_delivery.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付订单响应DTO
 * @author 32584
 */
@Data
public class PaymentOrderResponseDTO {
    
    /**
     * 支付ID
     */
    private Integer paymentId;
    
    /**
     * 订单ID
     */
    private Integer orderId;
    
    /**
     * 支付金额
     */
    private BigDecimal amount;
    
    /**
     * 支付方式
     */
    private String paymentMethod;
    
    /**
     * 支付状态
     */
    private String status;
    
    /**
     * 第三方交易ID
     */
    private String transactionId;
    
    /**
     * 支付链接（用于跳转到第三方支付页面）
     */
    private String paymentUrl;
    
    /**
     * 二维码内容（用于扫码支付）
     */
    private String qrCode;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
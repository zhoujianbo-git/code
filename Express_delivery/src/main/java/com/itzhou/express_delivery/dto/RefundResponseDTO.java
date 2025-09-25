package com.itzhou.express_delivery.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款响应DTO
 * @author 32584
 */
@Data
public class RefundResponseDTO {
    
    /**
     * 支付ID
     */
    private Integer paymentId;
    
    /**
     * 订单ID
     */
    private Integer orderId;
    
    /**
     * 退款金额
     */
    private BigDecimal refundAmount;
    
    /**
     * 退款状态
     */
    private String refundStatus;
    
    /**
     * 退款交易ID
     */
    private String refundTransactionId;
    
    /**
     * 退款原因
     */
    private String refundReason;
    
    /**
     * 退款时间
     */
    private LocalDateTime refundAt;
}
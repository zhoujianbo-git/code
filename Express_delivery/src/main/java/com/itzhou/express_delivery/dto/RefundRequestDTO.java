package com.itzhou.express_delivery.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 退款请求DTO
 * @author 32584
 */
@Data
public class RefundRequestDTO {
    
    /**
     * 支付ID
     */
    @NotNull(message = "支付ID不能为空")
    private Integer paymentId;
    
    /**
     * 退款金额
     */
    @NotNull(message = "退款金额不能为空")
    @Positive(message = "退款金额必须大于0")
    private BigDecimal refundAmount;
    
    /**
     * 退款原因
     */
    private String refundReason;
}
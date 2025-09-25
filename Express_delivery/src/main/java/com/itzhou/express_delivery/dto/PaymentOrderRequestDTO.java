package com.itzhou.express_delivery.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 支付订单请求DTO
 * @author 32584
 */
@Data
public class PaymentOrderRequestDTO {
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Integer orderId;
    
    /**
     * 支付金额
     */
    @NotNull(message = "支付金额不能为空")
    @Positive(message = "支付金额必须大于0")
    private BigDecimal amount;
    
    /**
     * 支付方式 (alipay, wechat, balance)
     */
    @NotNull(message = "支付方式不能为空")
    private String paymentMethod;
    
    /**
     * 回调地址（可选）
     */
    private String notifyUrl;
    
    /**
     * 返回地址（可选）
     */
    private String returnUrl;
}
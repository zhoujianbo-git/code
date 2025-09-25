package com.itzhou.express_delivery.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付实体类
 * @author 32584
 * @description 针对表【payments】的数据库操作实体
 */
@Data
@TableName("payments")
public class Payments {
    /**
     * 支付ID（主键）
     */
    @TableId(value = "payment_id", type = IdType.AUTO)
    private Integer paymentId;

    /**
     * 订单ID
     */
    @TableField("order_id")
    private Integer orderId;

    /**
     * 支付金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 支付方式
     */
    @TableField("payment_method")
    private String paymentMethod;

    /**
     * 支付状态
     */
    @TableField("status")
    private String status;

    /**
     * 第三方交易ID
     */
    @TableField("transaction_id")
    private String transactionId;

    /**
     * 支付完成时间
     */
    @TableField("paid_at")
    private LocalDateTime paidAt;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
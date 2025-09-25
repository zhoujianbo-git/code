package com.itzhou.express_delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单统计DTO
 */
@Data
@Schema(description = "订单统计信息")
public class OrderStatisticsDTO {

    @Schema(description = "总订单数", example = "25")
    private Long totalOrders;

    @Schema(description = "待接单数量", example = "3")
    private Long pendingOrders;

    @Schema(description = "已接单数量", example = "5")
    private Long acceptedOrders;

    @Schema(description = "配送中数量", example = "2")
    private Long inDeliveryOrders;

    @Schema(description = "已完成数量", example = "12")
    private Long completedOrders;

    @Schema(description = "已取消数量", example = "3")
    private Long cancelledOrders;

    @Schema(description = "总支付金额", example = "156.50")
    private BigDecimal totalAmount;

    @Schema(description = "平均订单金额", example = "6.26")
    private BigDecimal averageAmount;

    @Schema(description = "本月订单数", example = "8")
    private Long monthlyOrders;

    @Schema(description = "本月支付金额", example = "48.00")
    private BigDecimal monthlyAmount;

    @Schema(description = "完成率（百分比）", example = "75.5")
    private Double completionRate;
}
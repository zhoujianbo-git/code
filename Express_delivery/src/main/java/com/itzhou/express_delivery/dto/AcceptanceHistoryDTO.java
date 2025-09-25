package com.itzhou.express_delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 接单历史记录DTO
 * @author 32584
 */
@Data
@Schema(description = "接单历史记录DTO")
public class AcceptanceHistoryDTO {

    @Schema(description = "订单ID", example = "1")
    private Integer orderId;

    @Schema(description = "订单编号", example = "ORD20240101001")
    private String orderNumber;

    @Schema(description = "代取员ID", example = "1")
    private Integer courierId;

    @Schema(description = "代取员姓名", example = "张三")
    private String courierName;

    @Schema(description = "代取员手机号", example = "13800138000")
    private String courierPhone;

    @Schema(description = "客户ID", example = "2")
    private Integer customerId;

    @Schema(description = "客户姓名", example = "李四")
    private String customerName;

    @Schema(description = "快递类型", example = "普通快递")
    private String itemType;

    @Schema(description = "取件地点", example = "菜鸟驿站")
    private String pickupLocation;

    @Schema(description = "送达地点", example = "宿舍楼下")
    private String deliveryLocation;

    @Schema(description = "奖励金额", example = "5.00")
    private BigDecimal reward;

    @Schema(description = "订单状态", example = "COMPLETED")
    private String status;

    @Schema(description = "接单时间", example = "2024-01-01T10:00:00")
    private LocalDateTime acceptedAt;

    @Schema(description = "接单时间(字符串)", example = "2024-01-01 10:00:00")
    private String acceptanceTime;

    @Schema(description = "开始配送时间", example = "2024-01-01T10:30:00")
    private LocalDateTime startDeliveryAt;

    @Schema(description = "完成时间", example = "2024-01-01T11:00:00")
    private LocalDateTime completedAt;

    @Schema(description = "完成时间(字符串)", example = "2024-01-01 11:00:00")
    private String completionTime;

    @Schema(description = "取消时间", example = "2024-01-01T10:15:00")
    private LocalDateTime cancelledAt;

    @Schema(description = "取消时间(字符串)", example = "2024-01-01 10:15:00")
    private String cancellationTime;

    @Schema(description = "接单备注", example = "我会尽快处理您的订单")
    private String acceptanceRemark;

    @Schema(description = "取消原因", example = "临时有事")
    private String cancelReason;

    @Schema(description = "订单创建时间", example = "2024-01-01T09:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "最后更新时间", example = "2024-01-01T11:00:00")
    private LocalDateTime updatedAt;
}
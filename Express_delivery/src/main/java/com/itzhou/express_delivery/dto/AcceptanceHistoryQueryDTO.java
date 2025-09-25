package com.itzhou.express_delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 接单历史记录查询DTO
 * @author 32584
 */
@Data
@Schema(description = "接单历史记录查询DTO")
public class AcceptanceHistoryQueryDTO {

    @Schema(description = "页码", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;

    @Schema(description = "每页数量", example = "10")
    @Min(value = 1, message = "每页数量必须大于0")
    private Integer size = 10;

    @Schema(description = "代取员ID", example = "1")
    @Positive(message = "代取员ID必须为正数")
    private Integer courierId;

    @Schema(description = "客户ID", example = "2")
    @Positive(message = "客户ID必须为正数")
    private Integer customerId;

    @Schema(description = "订单状态", example = "COMPLETED", allowableValues = {"ACCEPTED", "IN_DELIVERY", "COMPLETED", "CANCELLED"})
    private String status;

    @Schema(description = "快递类型ID", example = "1")
    @Positive(message = "快递类型ID必须为正数")
    private Integer typeId;

    @Schema(description = "取件地点", example = "菜鸟驿站")
    private String pickupLocation;

    @Schema(description = "送达地点", example = "宿舍楼下")
    private String deliveryLocation;

    @Schema(description = "物品类型", example = "文件")
    private String itemType;

    @Schema(description = "最小奖励金额", example = "5.00")
    private BigDecimal minReward;

    @Schema(description = "最大奖励金额", example = "20.00")
    private BigDecimal maxReward;

    @Schema(description = "开始时间", example = "2024-01-01 00:00:00")
    private String startTime;

    @Schema(description = "结束时间", example = "2024-12-31 23:59:59")
    private String endTime;

    @Schema(description = "排序字段", example = "acceptedAt", allowableValues = {"acceptedAt", "completedAt", "reward", "createdAt"})
    private String sortBy = "acceptedAt";

    @Schema(description = "排序方向", example = "desc", allowableValues = {"asc", "desc"})
    private String sortDirection = "desc";
}
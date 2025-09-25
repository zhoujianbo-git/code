package com.itzhou.express_delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 可接订单查询DTO
 * @author 32584
 */
@Data
@Schema(description = "可接订单查询DTO")
public class AvailableOrderQueryDTO {

    @Schema(description = "页码", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;

    @Schema(description = "每页数量", example = "10")
    @Min(value = 1, message = "每页数量必须大于0")
    private Integer size = 10;

    @Schema(description = "快递类型ID", example = "1")
    @Positive(message = "快递类型ID必须为正数")
    private Integer typeId;

    @Schema(description = "取件地点", example = "菜鸟驿站")
    private String pickupLocation;

    @Schema(description = "最小奖励金额", example = "5.00")
    private BigDecimal minReward;

    @Schema(description = "最大奖励金额", example = "20.00")
    private BigDecimal maxReward;

    @Schema(description = "排序字段", example = "createdAt", allowableValues = {"createdAt", "reward", "updatedAt"})
    private String sortBy = "createdAt";

    @Schema(description = "排序方向", example = "desc", allowableValues = {"asc", "desc"})
    private String sortDirection = "desc";
}
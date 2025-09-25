package com.itzhou.express_delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;

/**
 * 代取员订单查询DTO
 * @author 32584
 */
@Data
@Schema(description = "代取员订单查询DTO")
public class CourierOrderQueryDTO {

    @Schema(description = "页码", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;

    @Schema(description = "每页数量", example = "10")
    @Min(value = 1, message = "每页数量必须大于0")
    private Integer size = 10;

    @Schema(description = "订单状态", example = "ACCEPTED", allowableValues = {"ACCEPTED", "IN_DELIVERY", "COMPLETED", "CANCELLED"})
    private String status;

    @Schema(description = "开始时间", example = "2024-01-01 00:00:00")
    private String startTime;

    @Schema(description = "结束时间", example = "2024-12-31 23:59:59")
    private String endTime;

    @Schema(description = "排序字段", example = "createdAt", allowableValues = {"createdAt", "updatedAt", "reward"})
    private String sortBy = "updatedAt";

    @Schema(description = "排序方向", example = "desc", allowableValues = {"asc", "desc"})
    private String sortDirection = "desc";
}
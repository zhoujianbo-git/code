package com.itzhou.express_delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

/**
 * 代取员统计查询DTO
 * @author 32584
 */
@Data
@Schema(description = "代取员统计查询DTO")
public class CourierStatsQueryDTO {

    @Schema(description = "页码", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;

    @Schema(description = "每页数量", example = "10")
    @Min(value = 1, message = "每页数量必须大于0")
    private Integer size = 10;

    @Schema(description = "代取员ID", example = "1")
    @Positive(message = "代取员ID必须为正数")
    private Integer courierId;

    @Schema(description = "统计类型", example = "MONTHLY", allowableValues = {"DAILY", "WEEKLY", "MONTHLY", "YEARLY", "CUSTOM"})
    private String statsType = "MONTHLY";

    @Schema(description = "开始时间", example = "2024-01-01 00:00:00")
    private String startTime;

    @Schema(description = "结束时间", example = "2024-01-31 23:59:59")
    private String endTime;

    @Schema(description = "最小完成订单数", example = "10")
    private Integer minCompletedOrders;

    @Schema(description = "最小收入", example = "100.00")
    private String minEarnings;

    @Schema(description = "最小完成率", example = "80.00")
    private String minCompletionRate;

    @Schema(description = "最小评分", example = "4.0")
    private String minRating;

    @Schema(description = "排序字段", example = "totalEarnings", allowableValues = {"totalEarnings", "completedOrders", "completionRate", "averageRating", "monthlyRanking"})
    private String sortBy = "totalEarnings";

    @Schema(description = "排序方向", example = "desc", allowableValues = {"asc", "desc"})
    private String sortDirection = "desc";

    @Schema(description = "是否包含详细信息", example = "true")
    private Boolean includeDetails = false;
}
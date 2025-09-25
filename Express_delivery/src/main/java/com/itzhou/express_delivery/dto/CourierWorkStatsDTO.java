package com.itzhou.express_delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 代取员工作统计DTO
 * @author 32584
 */
@Data
@Schema(description = "代取员工作统计DTO")
public class CourierWorkStatsDTO {

    @Schema(description = "代取员ID", example = "1")
    private Integer courierId;

    @Schema(description = "代取员姓名", example = "张三")
    private String courierName;

    @Schema(description = "代取员手机号", example = "13800138000")
    private String courierPhone;

    @Schema(description = "统计类型", example = "MONTHLY")
    private String statsType;

    @Schema(description = "统计开始时间", example = "2024-01-01T00:00:00")
    private LocalDateTime startTime;

    @Schema(description = "统计结束时间", example = "2024-01-31T23:59:59")
    private LocalDateTime endTime;

    @Schema(description = "总接单数", example = "50")
    private Integer totalAcceptedOrders;

    @Schema(description = "已完成订单数", example = "45")
    private Integer completedOrders;

    @Schema(description = "已取消订单数", example = "3")
    private Integer cancelledOrders;

    @Schema(description = "进行中订单数", example = "2")
    private Integer inProgressOrders;

    @Schema(description = "完成率", example = "90.00")
    private BigDecimal completionRate;

    @Schema(description = "取消率", example = "6.00")
    private BigDecimal cancellationRate;

    @Schema(description = "总收入", example = "225.00")
    private BigDecimal totalEarnings;

    @Schema(description = "平均每单收入", example = "4.50")
    private BigDecimal averageEarningsPerOrder;

    @Schema(description = "最高单笔收入", example = "15.00")
    private BigDecimal maxEarningsPerOrder;

    @Schema(description = "最低单笔收入", example = "2.00")
    private BigDecimal minEarningsPerOrder;

    @Schema(description = "评分总数", example = "40")
    private Integer totalRatings;

    @Schema(description = "平均评分", example = "4.5")
    private BigDecimal averageRating;

    @Schema(description = "五星评价数", example = "25")
    private Integer fiveStarRatings;

    @Schema(description = "四星评价数", example = "10")
    private Integer fourStarRatings;

    @Schema(description = "三星评价数", example = "3")
    private Integer threeStarRatings;

    @Schema(description = "二星评价数", example = "1")
    private Integer twoStarRatings;

    @Schema(description = "一星评价数", example = "1")
    private Integer oneStarRatings;
}
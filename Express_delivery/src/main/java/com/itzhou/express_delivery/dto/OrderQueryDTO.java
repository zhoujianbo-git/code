package com.itzhou.express_delivery.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.itzhou.express_delivery.enums.OrderStatus;
import com.itzhou.express_delivery.validation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单查询DTO
 */
@Data
@Schema(description = "订单查询参数")
public class OrderQueryDTO {

    @Schema(description = "页码", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;

    @Schema(description = "每页数量", example = "10")
    @Min(value = 1, message = "每页数量必须大于0")
    private Integer size = 10;

    @Schema(description = "订单状态", example = "PENDING")
    @EnumValue(enumClass = OrderStatus.class, nullable = true, message = "订单状态不正确")
    private String status;

    @Schema(description = "客户ID", example = "1")
    @Positive(message = "客户ID必须为正数")
    private Integer customerId;

    @Schema(description = "代取员ID", example = "1")
    @Positive(message = "代取员ID必须为正数")
    private Integer courierId;

    @Schema(description = "快递类型ID", example = "1")
    @Positive(message = "快递类型ID必须为正数")
    private Integer typeId;

    // 时间范围查询
    @Schema(description = "开始时间", example = "2024-01-01 00:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "结束时间", example = "2024-12-31 23:59:59")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    // 搜索功能
    @Schema(description = "搜索关键词（支持订单描述、取件码搜索）", example = "文件")
    @Size(max = 100, message = "搜索关键词长度不能超过100个字符")
    private String keyword;

    @Schema(description = "取件地点搜索", example = "图书馆")
    @Size(max = 100, message = "取件地点长度不能超过100个字符")
    private String pickupLocation;

    @Schema(description = "取件码搜索", example = "ABC123")
    @Size(max = 20, message = "取件码长度不能超过20个字符")
    private String pickupCode;

    // 排序选项
    @Schema(description = "排序字段", example = "createdAt", allowableValues = {"createdAt", "updatedAt", "reward"})
    private String sortBy = "createdAt";

    @Schema(description = "排序方向", example = "desc", allowableValues = {"asc", "desc"})
    private String sortDirection = "desc";
}
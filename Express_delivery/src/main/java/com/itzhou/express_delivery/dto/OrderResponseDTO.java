package com.itzhou.express_delivery.dto;

import com.itzhou.express_delivery.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单响应DTO
 */
@Data
@Schema(description = "订单信息")
public class OrderResponseDTO {

    @Schema(description = "订单ID", example = "1")
    private Integer orderId;

    @Schema(description = "客户信息")
    private UserSimpleDTO customer;

    @Schema(description = "快递类型信息")
    private ItemTypeDTO itemType;

    @Schema(description = "取件地点", example = "菜鸟驿站")
    private String pickupLocation;

    @Schema(description = "取件码", example = "1234")
    private String pickupCode;

    @Schema(description = "配送地址信息")
    private AddressResponseDTO deliveryAddress;

    @Schema(description = "订单描述", example = "普通快递，请小心轻放")
    private String description;

    @Schema(description = "代取费用", example = "5.00")
    private BigDecimal reward;

    @Schema(description = "订单状态", example = "PENDING")
    private OrderStatus status;

    @Schema(description = "代取员信息")
    private UserSimpleDTO courier;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @Schema(description = "完成时间")
    private LocalDateTime completedAt;

    /**
     * 用户简单信息DTO
     */
    @Data
    @Schema(description = "用户简单信息")
    public static class UserSimpleDTO {
        @Schema(description = "用户ID", example = "1")
        private Integer userId;

        @Schema(description = "用户名", example = "zhangsan")
        private String username;

        @Schema(description = "真实姓名", example = "张三")
        private String realName;

        @Schema(description = "手机号", example = "13800138000")
        private String phone;
    }

    /**
     * 快递类型DTO
     */
    @Data
    @Schema(description = "快递类型信息")
    public static class ItemTypeDTO {
        @Schema(description = "类型ID", example = "1")
        private Integer typeId;

        @Schema(description = "类型名称", example = "普通快递")
        private String typeName;

        @Schema(description = "类型描述", example = "一般快递包裹")
        private String description;
    }
}